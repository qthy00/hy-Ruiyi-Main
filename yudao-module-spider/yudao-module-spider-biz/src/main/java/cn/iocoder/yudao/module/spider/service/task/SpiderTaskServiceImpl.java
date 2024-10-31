package cn.iocoder.yudao.module.spider.service.task;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.infra.api.file.FileApi;
import cn.iocoder.yudao.module.spider.controller.admin.task.vo.*;
import cn.iocoder.yudao.module.spider.controller.admin.tasklist.vo.TaskListRespVO;
import cn.iocoder.yudao.module.spider.dal.dataobject.tasklist.TaskListDO;
import cn.iocoder.yudao.module.spider.dal.dataobject.tasklist.TaskRuleDO;
import cn.iocoder.yudao.module.spider.dal.dataobject.tasklist.TaskUrlDO;
import cn.iocoder.yudao.module.spider.dal.dataobject.tasklog.TaskLogDO;
import cn.iocoder.yudao.module.spider.enums.CollectionStatus;
import cn.iocoder.yudao.module.spider.enums.HandleResultOption;
import cn.iocoder.yudao.module.spider.mq.producer.collection.CollectionProducer;
import cn.iocoder.yudao.module.spider.service.tasklist.TaskListService;
import cn.iocoder.yudao.module.spider.service.tasklog.TaskLogService;
import cn.iocoder.yudao.module.spider.tools.HyGetWebCode;
import cn.iocoder.yudao.module.spider.tools.HyResultProcessing;
import cn.iocoder.yudao.module.spider.utils.StringUtils;
import com.alibaba.fastjson.JSON;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.lang.model.util.Elements;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.InvocationTargetException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLStreamHandler;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.spider.enums.ErrorCodeConstants.TEST_URL_NOT_EXISTS;
import static cn.iocoder.yudao.module.spider.framework.job.SpiderJobConfiguration.SPIDER_THREAD_POOL_TASK_EXECUTOR;
import static cn.iocoder.yudao.module.spider.tools.HyResultProcessing.spiderExtractAndFormat;

/**
 * @author Lilia
 * @Description
 * @date 2024-10-04 6:24
 **/
@Service
@Slf4j
public class SpiderTaskServiceImpl implements SpiderTaskService {
    @Value("${qthy.env}")
    private String env;
    @Value("${qthy.spider.root-url}")
    private String rootDir;
    @Value("${qthy.spider.base-url}")
    private String baseUrl;

    /**
     * 通知超时时间，单位：秒
     */
    public static final int COLLECTION_TIMEOUT = 120;

    @Resource
    private FileApi fileApi;

    @Resource
    private RedisTemplate<String, String> redisTemplate;

    @Resource
    private TaskListService taskListService;

    @Resource
    private TaskLogService taskLogService;

    @Resource
    private CollectionProducer collectionProducer;

    @Resource(name = SPIDER_THREAD_POOL_TASK_EXECUTOR)
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Override
    public List<SpiderTaskTestRespVO> getTaskTest(SpiderTaskTestReqVO reqVO) {
        // 1. 校验
        if (reqVO.getUrl().isEmpty()) {
            throw exception(TEST_URL_NOT_EXISTS);
        }

        List<TaskRuleDO> ruleList = reqVO.getTaskRule();
        // 2. 按采集规则处理源码
        return getCollectionData(reqVO.getUrl(), ruleList);
    }


    @Override
    public List<SpiderTaskTestListRespVO> getTaskTestList(UrlPropertiesVO reqVO) {
        // 1. 解析地址
        List<String> urlList  = List.of(reqVO.getUrls().split("\n"));
        // 2. 按采集规则处理源码
        return fetchAndProcessUrls2(urlList, reqVO);
    }



    public List<SpiderTaskTestRespVO> getCollectionData(String url, List<TaskRuleDO> ruleList) {
        List<SpiderTaskTestRespVO> handleResults = new ArrayList<>();
        // 2. 按采集规则处理源码
        for (TaskRuleDO rule : ruleList) {
            // 2.1 解析规则
            RulePropertiesVO propertiesVO = parseProperties(rule.getProperties(), RulePropertiesVO.class, rule.getName());
            // 2.2 跳过未激活的规则
            if (rule.getStatus().equals(1)) {
                continue;
            }
            String result = "";
            // 2.3  判断处理方式：源码采集 Vs 固定数据
            if (propertiesVO.getIsFixed().equals(0)) {
                // 获取网页端源码
                try {
                    String origin = HyGetWebCode.getWebRequest(url);
                    if (origin == null) {
                        continue;
                    }
                    result = processOriginCollection(propertiesVO, origin);
                }catch (Exception e){
                    log.error("采集失败",e);
                }
            } else {
                // 2.4 固定数据
                result = processFixedData(propertiesVO);
            }
            handleResults.add(new SpiderTaskTestRespVO().setRuleName(rule.getName()).setRuleResult(result));
        }
        return handleResults;
    }




    @Override
    public void startTask(Integer taskId, Long userId) throws InterruptedException {
        // 0. 修改任务状态
        taskListService.updateTaskCollectionStatus(taskId, CollectionStatus.IN_PROGRESS);

        // 1. 获取任务信息
        TaskListRespVO task = taskListService.getTaskList(taskId);

        // 2. 获取需要采集的地址
        Map<String, Map<String, String>> listToHandle = handleTaskUrls(task.getTaskUrls());

        List<TaskLogDO> createList = new ArrayList<>();
        // 4. 遍历需要采集的地址处理每一个网址获得采集数据
        // 2. 异步执行采集
        CountDownLatch latch = new CountDownLatch(listToHandle.size());

        for (Map.Entry<String, Map<String, String>> urlEntry : listToHandle.entrySet()) {
            threadPoolTaskExecutor.execute(() -> {
                try {
                    createList.addAll(executeCollection(urlEntry, task.getTaskRules(), task.getId()));
                } finally {
                    latch.countDown();
                }
            });

        }
        // 等待完成
        awaitExecuteCollection(latch);
        // 5. 将采集结果存储到数据库
        saveCollectionData(createList);
        // 6. 采集完毕通知消息队列
        collectionProducer.sendCollectionFinished(task.getId(), task.getTaskName(), userId);
    }

    private void awaitExecuteCollection(CountDownLatch latch) throws InterruptedException {
        long size = latch.getCount();
        for (int i = 0; i < COLLECTION_TIMEOUT; i++) {
            if (latch.await(1L, TimeUnit.SECONDS)) {
                return;
            }
            log.info("[awaitExecuteNotify][任务处理中， 总任务数({}) 剩余任务数({})]", size, latch.getCount());
        }
        log.error("[awaitExecuteNotify][任务未处理完，总任务数({}) 剩余任务数({})]", size, latch.getCount());
    }

    private List<TaskLogDO> executeCollection(Map.Entry<String, Map<String, String>> urlEntry, List<TaskRuleDO> ruleList, Integer taskId) {
        String url = urlEntry.getKey();
        Map<String, String> tagsMap = urlEntry.getValue();

        List<TaskLogDO> createList = new ArrayList<>();

        // 4.1 根据采集规则获取处理结果
        List<SpiderTaskTestRespVO> collectionData = getCollectionData(url, ruleList);

        if (tagsMap != null && !tagsMap.isEmpty()) {
            for (Map.Entry<String, String> tag : tagsMap.entrySet()) {
                collectionData.add(new SpiderTaskTestRespVO().setRuleName(tag.getKey()).setRuleResult(tag.getValue()));
            }
        }

        TaskLogDO taskLogDO = new TaskLogDO()
                .setTaskId(taskId)
                .setUrl(url)
                .setData(JSON.toJSONString(collectionData))
                .setCollected(true);
        createList.add(taskLogDO);

        return createList;
    }


    private void saveCollectionData(List<TaskLogDO> createList) {
        List<TaskLogDO> uniqueData = new ArrayList<>();

        for (TaskLogDO data : createList) {
            TaskLogDO taskLogDO = taskLogService.selectTaskLogByTaskIdAndUrl(data.getTaskId(), data.getUrl());
            if(taskLogDO == null){
                uniqueData.add(data);
            }
        }
        taskLogService.createBatchTaskLog(uniqueData);
    }

    private Map<String, Map<String, String>> handleTaskUrls(List<TaskUrlDO> taskUrls) {
        Map<String, Map<String, String>> resultList  = new HashMap<>();
        // 1. 遍历地址规则
        for (TaskUrlDO taskUrl : taskUrls) {
            // 只处理状态为激活的规则
            if(taskUrl.getStatus().equals(0)){
                // 2. 解析地址规则
                UrlPropertiesVO propertiesVO = parseProperties(taskUrl.getProperties(), UrlPropertiesVO.class, taskUrl.getName());
                List<String> urlList  = List.of(propertiesVO.getUrls().split("\n"));
                // 3. 根据是否为内容页做不同处理
                if(propertiesVO.getContentPage()){
                    resultList.putAll(createUrlMaps(urlList));
                }else{
                    resultList.putAll(fetchAndProcessUrls(urlList, propertiesVO));
                }
            }
        }
        return resultList;
    }

    private Map<String, Map<String, String>> createUrlMaps(List<String> urls) {
        Map<String, Map<String, String>> urlMap = new HashMap<>();
        for (String url : urls) {
            urlMap.put(url, new HashMap<>());
        }
        return urlMap;
    }

    private Map<String, Map<String, String>> fetchAndProcessUrls(List<String> gateUrls, UrlPropertiesVO properties) {
        Map<String, Map<String, String>> resultMap = new HashMap<>();

        for (String gateUrl : gateUrls) {
            resultMap.putAll(processUrls(gateUrl, properties));
        }
        return resultMap;
    }

    private List<SpiderTaskTestListRespVO> fetchAndProcessUrls2(List<String> gateUrls, UrlPropertiesVO properties) {
        List<SpiderTaskTestListRespVO> result = new ArrayList<>();
        for (String gateUrl : gateUrls) {
            Map<String, Map<String, String>> urlMap = processUrls(gateUrl, properties);
            List<String> urls = new ArrayList<>();
            for (Map.Entry<String, Map<String, String>> entry : urlMap.entrySet()) {
                urls.add(entry.getKey());
            }
            SpiderTaskTestListRespVO vo = new SpiderTaskTestListRespVO()
                    .setTitle("列表页地址："+ gateUrl)
                    .setUrls(urls);
            result.add(vo);
        }
        return result;
    }

    private Map<String, Map<String, String>> processUrls(String gateUrl, UrlPropertiesVO properties) {
        Map<String, Map<String, String>> urlMap = new HashMap<>();
        try {
            // 获取网页端源码
            String source = HyGetWebCode.getWebRequest(gateUrl);
            if (!source.isBlank()) {
                source = HyResultProcessing.extractContent(source, properties.getUrlsSetting().getStart(), properties.getUrlsSetting().getEnd(), false);
                urlMap.putAll(HyResultProcessing.processString(source,
                        properties.getUrlsRule(),
                        properties.getSewUrl(),
                        properties.getUrlsFilter().getExclude(),
                        properties.getUrlsFilter().getInclude()));

            }
        } catch (Exception e) {
            log.error("Error fetching web code for URL: {}", gateUrl, e);
        }
        return urlMap;
    }

    @Override
    public void pauseTask(Integer taskId) {

    }

    @Override
    public void resumeTask(Integer taskId) {

    }

    @Override
    public void stopTask(Integer taskId) {

    }

    /**
     * 处理属性的json数据
     * @param source json数据
     * @param clazz 属性类
     * @param name 规则名称
     * @return 属性对象
     * @param <T> 属性对象类型
     */
    private <T> T parseProperties(String source, Class<T> clazz, String name) {
        Object jsonObject = StringUtils.convertJsonToObject(source);
        T propertiesVO = BeanUtils.toBean(jsonObject, clazz);
        try {
            clazz.getMethod("setRuleName", String.class).invoke(propertiesVO, name);
        } catch (Exception e) {
            log.error("setRuleName error", e);
        }
        return propertiesVO;
    }

    private String processOriginCollection(RulePropertiesVO propertiesVO, String origin) throws IOException {
        // 2.3.1 采集源码区域设置
        RulePropertiesVO.AcqOriginSetting originSetting = propertiesVO.getOriginSetting();
        if (originSetting.getIsSetting()) {
            origin = HyResultProcessing.extractContent(origin, originSetting.getStart(), originSetting.getEnd(), false);
        }
        if (origin == null) {
            return "";
        }
        // 2.3.2 采集内容规则
        RulePropertiesVO.AcqRule acqRule = propertiesVO.getRule();
        String matchPattern = acqRule.getMatchRule();
        String resultFormat = acqRule.getResultRule();
        Boolean isLoop = acqRule.getRepeat();
        String delimiter = acqRule.getDelimiter().isBlank() ? "###" : acqRule.getDelimiter();

        // 根据是否需要循环处理结果
        String result = isLoop
                ? spiderExtractAndFormat(origin, matchPattern, resultFormat, delimiter)
                : spiderExtractAndFormat(origin, matchPattern, resultFormat);


        // 2.3.3 处理结果
        for (RulePropertiesVO.HandleFlowArray array : propertiesVO.getHandleResult().getHandleFlow()) {
            result = spiderHandleResult(result, array.getValue(), propertiesVO.getHandleResult());
        }

        // 2.3.4 结果过滤
        result = applyContentFilter(result, propertiesVO.getHandleResult().getContentFilter());

        // 2.3.5 文件下载
        result = downloadFile(result, propertiesVO.getHandleResult().getFileDownload(), delimiter);

        return result;
    }

    // 文件下载处理
    private String downloadFile(String result, RulePropertiesVO.FileDownload fileConfig, String delimiter) throws IOException {
        if (!fileConfig.getFile() || result == null || result.isBlank()) {
            return result;
        }
        // 文件夹命名规则——时间
        String dir = HyResultProcessing.convertDateTimeFormat(fileConfig.getDir(), false);

        // 下载文件地址
        String[] urls = result.split(delimiter);
        // 返回服务器下载地址
        List<String> openUrls = new ArrayList<>();
        for (String url : urls) {
            if(url.startsWith("//")){
                url = "https:" + url;
            }
            String fileName = url.substring(url.lastIndexOf("/") + 1);
            // 文件夹命名规则——文件后缀
            dir = HyResultProcessing.convertExtName(fileName, dir);
            // 存储地址
            String targetPath = rootDir + baseUrl + dir + "/";
            String openUrl = fileApi.downloadFile(url, targetPath, fileName);
            openUrls.add(openUrl);
        }
        return String.join(delimiter, openUrls);
    }


    // 结果集过滤相关方法
    public String applyContentFilter(String result, RulePropertiesVO.ContentFilter filter) {
        boolean isFilter = true;
        boolean flag = false;

        // 过滤条件：根据长度过滤
        if (filter.getNeedFilter()) {
            isFilter = switch (filter.getLengthOption()) {
                case 1 -> result.length() > filter.getLength();  // 大于
                case 2 -> result.length() == filter.getLength(); // 等于
                case 3 -> result.length() < filter.getLength();  // 小于
                default -> true;  // 默认不过滤
            };
        }

        // 过滤条件：包含的字符串
        if (!filter.getInclude().isBlank() && isFilter) {
            flag = !result.contains(filter.getInclude());  // 如果结果不包含 filter.getInclude()，则不满足
        }

        // 过滤条件：排除的字符串
        if (!filter.getExclude().isBlank() && isFilter) {
            flag = result.contains(filter.getExclude());  // 如果结果包含 filter.getExclude()，则不满足
        }

        // 过滤条件：结果不能为空
        if (filter.getNotEmpty()) {
            flag = result.isBlank();  // 如果结果为空，则不满足
        }

        // 如果过滤条件不满足，返回特定信息
        if (flag) {
            return "[--不满足过滤条件，该采集任务将不予发布--]";
        }

        // 过滤条件满足，返回原结果
        return result;
    }

    private String processFixedData(RulePropertiesVO propertiesVO) {
        RulePropertiesVO.AcqFixedData fixedData = propertiesVO.getFixedData();
        RulePropertiesVO.RandomNumber randomNumber = fixedData.getRandomNumber();
        String result = "";
        if (!fixedData.getFixedString().isBlank()) {
            result = fixedData.getFixedString();
        }
        if (!fixedData.getRandomString().isBlank() && fixedData.getRandomLength() > 0) {
            result = HyResultProcessing.getRandomString(fixedData.getRandomString(), fixedData.getRandomLength());
        }
        if (randomNumber.getMin() > 0 && randomNumber.getMax() > 0) {
            result = HyResultProcessing.getRandomNumber(randomNumber.getMin(), randomNumber.getMax());
        }
        if (!fixedData.getRandomInfo().isBlank()) {
            result = HyResultProcessing.getRandomInfo(fixedData.getRandomInfo());
        }
        if (!fixedData.getTimeFormat().isBlank()) {
            result = HyResultProcessing.getTime(fixedData.getTimeFormat());
        }
        if (fixedData.getTimeStamp() >= 0) {
            result = HyResultProcessing.getTimeStamp(fixedData.getTimeStamp());
        }
        return result;
    }

    public String spiderHandleResult(String data, Integer optionValue, RulePropertiesVO.AcqHandleResult handleResult) {
        if (optionValue == null) {
            return data;
        }
        HandleResultOption option = HandleResultOption.fromValue(optionValue);

        // 定义一个映射表，将处理逻辑与枚举项关联
        Map<HandleResultOption, Function<String, String>> handlers = new HashMap<>();
        handlers.put(HandleResultOption.HANDLE_HTML_TAG, d -> handleHtmlTag(d, handleResult.getHandleHtmlTag()));
        handlers.put(HandleResultOption.REPLACE_CONTENT, d -> replaceContent(d, handleResult.getReplaceContent()));
        handlers.put(HandleResultOption.TRANSFER_DATA, d -> transferData(d, handleResult.getTransferData()));
        handlers.put(HandleResultOption.HANDLE_IMAGE, d -> handleImage(d, handleResult.getHandleImage()));
        handlers.put(HandleResultOption.PREFIX_OR_SUFFIX, d -> prefixOrSuffix(d, handleResult.getPrefixOrSuffix()));
        handlers.put(HandleResultOption.HANDLE_INSERT, d -> handleInsert(d, handleResult.getHandleInsert()));
        handlers.put(HandleResultOption.CHAR_LENGTH, d -> String.valueOf(charLength(d, handleResult.getCharLength())));
        handlers.put(HandleResultOption.FILL_VALUE, d -> fillValue(d, handleResult.getFillValue()));
        handlers.put(HandleResultOption.SUMMARY_LENGTH, d -> summaryLength(d, handleResult.getSummaryLength()));
        handlers.put(HandleResultOption.SEPARATE_WORDS, d -> separateWords(d, handleResult.getSeparateWords()));

        // 使用映射表调用相应的处理逻辑
        return handlers.getOrDefault(option, d -> d).apply(data);
    }

    private String handleHtmlTag(String data, RulePropertiesVO.HandleHtmlTag handleHtmlTag) {
        // 将过滤的 HTML 标签用逗号分隔并替换 "###" 为逗号后，转为 Set
        Set<String> tags = Arrays.stream(handleHtmlTag.getFilterHtml().replace("###", ",").split(","))
                .collect(Collectors.toSet());
        // 根据过滤选项执行不同的处理操作
        return switch (handleHtmlTag.getFilterOption()) {
            case 1 -> HyResultProcessing.removeTags(data, tags);
            case 2 -> HyResultProcessing.cleanHtml(data, tags, null);
            case 3 -> HyResultProcessing.removeTagsButKeepContent(data, tags);
            default -> data;
        };
    }


    private String replaceContent(String data, List<RulePropertiesVO.ReplaceContentArray> replaceContent) {
        Map<String, String> replacements = new HashMap<>();
        for (RulePropertiesVO.ReplaceContentArray item : replaceContent) {
            replacements.put(item.getFrom(), item.getTo());
        }
        return HyResultProcessing.replaceText(data, replacements);
    }

    private String transferData(String data, RulePropertiesVO.TransferData transferData) {
        // 简繁体转换
        boolean isSimplified = transferData.getSimpleOrTraditional() == 1;
        data = HyResultProcessing.convertChinese(data, isSimplified);
        // 拼音大小写转换
        data = HyResultProcessing.convertToPinyin(data, transferData.getUpOrLower(), transferData.getSeparator(), transferData.getUseTune(), transferData.getContentLength());
        return data;
    }

    private String handleImage(String data, RulePropertiesVO.HandleImage handleImage) {
        // 处理分隔符，若为空则使用默认分隔符 ###
        String imgSeparator = handleImage.getImgSeparator();
        if (imgSeparator == null || imgSeparator.isBlank()) {
            imgSeparator = "###";
        }
        return HyResultProcessing.extractImageUrls(data, handleImage.getFilterImage().equals(1), imgSeparator);
    }

    private String prefixOrSuffix(String data, RulePropertiesVO.PrefixOrSuffix prefixOrSuffix) {
        if (prefixOrSuffix.getNoPrefixOrSuffix()) {
            return data;
        }
        return HyResultProcessing.addContent(data, prefixOrSuffix.getPrefix(), prefixOrSuffix.getSuffix());
    }


    private String handleInsert(String data, RulePropertiesVO.AcqFile handleInsert) {

        //判断是文件插入还是字符串插入
        if (handleInsert.getFilterInsert()) {
            // 获取文件路径
            String fileUrl = handleInsert.getFileUrl();
            String fileName = "spider:" + extractSpecificString(fileUrl);
            // 尝试从 Redis 中获取内容
            List<String> content = redisTemplate.opsForList().range(fileName, 0, -1);

            if (content == null || content.isEmpty()) {
                content = fetchContent(fileUrl);
                if (content != null) {
                    redisTemplate.opsForList().leftPushAll(fileName, content);
                    redisTemplate.expire(fileName, 1, TimeUnit.DAYS);
                }
            }
            data = HyResultProcessing.insertContentRandomly(data, content, handleInsert.getFileReader(), handleInsert.getNoHtml());
        } else {
            // 随机插入
            data = HyResultProcessing.insertContentRandomly(data, handleInsert.getContent(), handleInsert.getFileReader(), handleInsert.getNoHtml());
        }
        return data;
    }

    private int charLength(String data, Boolean charLength) {
        return HyResultProcessing.calculateStringLength(data, !charLength);
    }

    private String fillValue(String data, String fillValue) {
        return (data == null || data.isBlank()) ? fillValue : data;
    }

    private String summaryLength(String data, Integer summaryLength) {
        HyResultProcessing.summarizeArticle(data, 3, summaryLength);
        return data;
    }

    private String separateWords(String data, RulePropertiesVO.SeparateWords separateWords) {
        // 将文章分割成句子
        String[] sentences = data.split("(?<=。|！|？)");
        // 计算词频
        Map<String, Integer> wordFrequencies = HyResultProcessing.getWordFrequencies(sentences);
        // 提取前指定数量的高频词
        List<String> result = wordFrequencies.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(separateWords.getAmount())
                .map(Map.Entry::getKey)
                .toList();
        // 处理分隔符，若为空则使用默认分隔符 ###
        String wordSeparator = separateWords.getWordSeparator();
        if (wordSeparator == null || wordSeparator.isBlank()) {
            wordSeparator = "###";
        }
        return String.join(wordSeparator, result);
    }

    // 从路径中获取md5值
    private String extractSpecificString(String url) {
        // 找到最后一个斜杠的位置
        int lastSlashIndex = url.lastIndexOf('/');
        // 找到文件名的结束位置，即最后的 .txt
        int dotIndex = url.lastIndexOf('.');
        // 使用 substring 提取文件名
        return url.substring(lastSlashIndex + 1, dotIndex); // 返回提取的字符串
    }


    private List<String> fetchContent(String fileUrl) {
        List<String> content = new ArrayList<>();
        // 判断是否为本地环境，本地环境发请求到服务器读取
        if ("local".equals(this.env)) {
            fetchFromServer(fileUrl, content);
        } else if (fileUrl.contains("dd.qthy.cc")) {
            String modifiedUrl = modifyFileUrl(fileUrl);
            // 读取文件内容
            content = fileApi.readTextToList(modifiedUrl);
        }
        return content;
    }

    private void fetchFromServer(String fileUrl, List<String> content) {
        try {
            // 使用 URI 构造 URL
            URI uri = new URI(fileUrl);
            HttpURLConnection connection = (HttpURLConnection) uri.toURL().openConnection();
            connection.setRequestMethod("GET");

            // 获取响应码
            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                // 使用 BufferedReader 读取内容
                try (BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
                    String inputLine;
                    while ((inputLine = in.readLine()) != null) {
                        content.add(inputLine);
                    }
                }
            } else {
                throw new IOException("Failed to fetch document. HTTP Status: " + responseCode);
            }
        } catch (URISyntaxException e) {
            log.error("Invalid URL: " + fileUrl);
        } catch (IOException e) {
            log.error("Error fetching document: " + e.getMessage());
        }
    }

    private String modifyFileUrl(String fileUrl) {
        return fileUrl.replace("http://dd.qthy.cc", "/wwwqthy")
                .replace("https://dd.qthy.cc", "/wwwqthy");
    }


}
