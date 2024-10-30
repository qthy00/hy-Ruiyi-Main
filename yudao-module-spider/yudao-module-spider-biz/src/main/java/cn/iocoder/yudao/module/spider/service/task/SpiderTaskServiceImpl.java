package cn.iocoder.yudao.module.spider.service.task;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.infra.api.file.FileApi;
import cn.iocoder.yudao.module.spider.controller.admin.task.vo.RulePropertiesVO;
import cn.iocoder.yudao.module.spider.controller.admin.task.vo.SpiderTaskTestReqVO;
import cn.iocoder.yudao.module.spider.controller.admin.task.vo.SpiderTaskTestRespVO;
import cn.iocoder.yudao.module.spider.controller.admin.tasklist.vo.TaskListRespVO;
import cn.iocoder.yudao.module.spider.dal.dataobject.tasklist.TaskListDO;
import cn.iocoder.yudao.module.spider.dal.dataobject.tasklist.TaskRuleDO;
import cn.iocoder.yudao.module.spider.dal.dataobject.tasklist.TaskUrlDO;
import cn.iocoder.yudao.module.spider.enums.HandleResultOption;
import cn.iocoder.yudao.module.spider.mq.producer.collection.CollectionProducer;
import cn.iocoder.yudao.module.spider.service.tasklist.TaskListService;
import cn.iocoder.yudao.module.spider.tools.HyGetWebCode;
import cn.iocoder.yudao.module.spider.tools.HyResultProcessing;
import cn.iocoder.yudao.module.spider.utils.StringUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLStreamHandler;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.spider.enums.ErrorCodeConstants.TEST_URL_NOT_EXISTS;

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
    @Value("${qthy.spider.access-url}")
    private String accessUrl;

    @Resource
    private FileApi fileApi;

    @Resource
    private RedisTemplate<String, String> redisTemplate;

    @Resource
    private TaskListService taskListService;

    @Resource
    private CollectionProducer collectionProducer;

    @Override
    public List<SpiderTaskTestRespVO> getTaskTest(SpiderTaskTestReqVO reqVO) throws Exception {
        if (reqVO.getUrl().isEmpty()) {
            throw exception(TEST_URL_NOT_EXISTS);
        }
        //if (!HyGetWebCode.isURLAccessible(reqVO.getUrl())) {
        //    throw exception(TEST_URL_ACCESS_DENIED);
        //}

        List<TaskRuleDO> ruleList = reqVO.getTaskRule();
        List<SpiderTaskTestRespVO> handleResults = new ArrayList<>();
        // 2. 按采集规则处理源码
        for (TaskRuleDO rule : ruleList) {
            // 2.1 解析规则
            RulePropertiesVO propertiesVO = parseRuleProperties(rule);
            // 2.2 跳过未激活的规则
            if (rule.getStatus().equals(0)) {
                continue;
            }
            String result = "";
            // 2.3  判断处理方式：源码采集 Vs 固定数据
            if (propertiesVO.getIsFixed().equals(0)) {
                // 获取网页端源码
                String origin = HyGetWebCode.getWebRequest(reqVO.getUrl());
                if (origin == null) {
                    continue;
                }
                result = processOriginCollection(propertiesVO, origin);


            } else {
                // 2.4 固定数据
                result = processFixedData(propertiesVO);
            }
            handleResults.add(new SpiderTaskTestRespVO().setRuleName(rule.getName()).setRuleResult(result));
        }
        return handleResults;
    }


    /**
     * 1. 获取任务信息
     * 2. 获取采集规则
     * 3. 根据采集规则获取采集结果
     * 4. 将采集结果存储到数据库
     * 5. 采集完毕通知消息队列
     * @param taskId 任务id
     */

    @Override
    public void startTask(Integer taskId) {
        // 1. 获取任务信息
        TaskListRespVO task = taskListService.getTaskList(taskId);
        // 2. 获取需要采集的地址
        List<String> urls = handleTaskUrls(task.getTaskUrls());
        // 3. 获取采集规则
        List<TaskRuleDO> ruleList = task.getTaskRules();


    }

    private List<String> handleTaskUrls(List<TaskUrlDO> taskUrls) {
        List<String> urls = new ArrayList<>();
        for (TaskUrlDO taskUrl : taskUrls) {
            if(taskUrl.getStatus().equals(0)){

            }
        }
        return urls;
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


    private RulePropertiesVO parseRuleProperties(TaskRuleDO rule) throws Exception {
        Object jsonObject = StringUtils.convertJsonToObject(rule.getProperties());
        RulePropertiesVO propertiesVO = BeanUtils.toBean(jsonObject, RulePropertiesVO.class);
        propertiesVO.setRuleName(rule.getName());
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
                ? HyResultProcessing.spiderExtractAndFormat(origin, matchPattern, resultFormat, delimiter)
                : HyResultProcessing.spiderExtractAndFormat(origin, matchPattern, resultFormat);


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
