package cn.iocoder.yudao.module.spider.service.task;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.spider.controller.admin.task.vo.RulePropertiesVO;
import cn.iocoder.yudao.module.spider.controller.admin.task.vo.SpiderTaskTestReqVO;
import cn.iocoder.yudao.module.spider.controller.admin.task.vo.SpiderTaskTestRespVO;
import cn.iocoder.yudao.module.spider.controller.admin.tasklist.vo.dal.dataobject.tasklist.TaskRuleDO;
import cn.iocoder.yudao.module.spider.enums.HandleResultOption;
import cn.iocoder.yudao.module.spider.tools.HyGetWebCode;
import cn.iocoder.yudao.module.spider.tools.HyResultProcessing;
import cn.iocoder.yudao.module.spider.utils.StringUtils;
import cn.iocoder.yudao.module.system.api.tools.web.HyExtractContentApi;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.spider.enums.ErrorCodeConstants.TEST_URL_ACCESS_DENIED;
import static cn.iocoder.yudao.module.spider.enums.ErrorCodeConstants.TEST_URL_NOT_EXISTS;
import static cn.iocoder.yudao.module.spider.tools.HyResultProcessing.removeTags;

/**
 * @author Lilia
 * @Description
 * @date 2024-10-04 6:24
 **/
@Service
@Slf4j
public class SpiderTaskServiceImpl implements SpiderTaskService {


    @Resource
    private HyExtractContentApi hyExtractContentApi;

    @Override
    public CommonResult<SpiderTaskTestRespVO> getTaskTest(SpiderTaskTestReqVO reqVO) throws Exception {
        if (reqVO.getUrl().isEmpty()) {
            throw exception(TEST_URL_NOT_EXISTS);
        }
        if (!HyGetWebCode.isURLAccessible(reqVO.getUrl())) {
            throw exception(TEST_URL_ACCESS_DENIED);
        }
        // 1. 获取网页端源码
        String origin = HyGetWebCode.getWebRequest(reqVO.getUrl());

        List<TaskRuleDO> ruleList = reqVO.getTaskRule();
        log.info("hyGetCodeApi:{}", origin);
        // 2. 按采集规则处理源码
        for (TaskRuleDO rule : ruleList) {
            // 2.1 解析规则
            Object jsonObject = StringUtils.convertJsonToObject(rule.getProperties());
            RulePropertiesVO propertiesVO = BeanUtils.toBean(jsonObject, RulePropertiesVO.class);
            propertiesVO.setRuleName(rule.getName());
            // 2.2 判断此条规则状态，如果规则状态为未激活，则对该规则不做处理，直接跳过
            if (rule.getStatus().equals(0)) {
                continue;
            }
            // 2.3  判断处理方式：源码采集 Vs 固定数据
            if (propertiesVO.getIsFixed().equals(0)) {
                // 2.3.1 固定数据
                RulePropertiesVO.AcqFixedData fixedData = propertiesVO.getFixedData();

            } else {
                // 2.3.2 源码采集
                RulePropertiesVO.AcqOriginSetting originSetting = propertiesVO.getOriginSetting();
                RulePropertiesVO.AcqRule acqRule = propertiesVO.getRule();
                RulePropertiesVO.AcqHandleResult handleResult = propertiesVO.getHandleResult();

                // 2.3.2.1 采集源码区域设置
                if (originSetting.getIsSetting()) {
                    String startPattern = originSetting.getStart();
                    String endPattern = originSetting.getEnd();
                    origin = hyExtractContentApi.extractContent(origin, startPattern, endPattern);
                    log.info("getOriginSetting:{}", origin);
                }

                // 2.3.2.2 采集内容规则
                String matchPattern = acqRule.getMatchRule();
                String resultFormat = acqRule.getResultRule();
                Boolean isLoop = acqRule.getRepeat();
                String delimiter = acqRule.getDelimiter().isBlank() ? acqRule.getDelimiter() : "###";
                String result = "";
                if(isLoop) {
                    result = HyResultProcessing.spiderExtractAndFormat(origin, matchPattern, resultFormat, delimiter);
                }else{
                    result = HyResultProcessing.spiderExtractAndFormat(origin, matchPattern, resultFormat);
                }
                // 2.3.2.3 处理结果
                for (RulePropertiesVO.HandleFlowArray array : handleResult.getHandleFlow()) {
                    result = spiderHandleResult(result, array.getValue(), handleResult);
                }

            }




            // 2.3. 处理内容区域

        }
        return null;
    }


    public static String spiderHandleResult(String data, Integer optionValue, RulePropertiesVO.AcqHandleResult handleResult) {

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

    private static String handleHtmlTag(String data, RulePropertiesVO.HandleHtmlTag handleHtmlTag) {
        // 将过滤的 HTML 标签用逗号分隔并替换 "###" 为逗号后，转为 Set
        Set<String> tags = Arrays.stream(handleHtmlTag.getFilterHtml().replace("###", ",").split(","))
                .collect(Collectors.toSet());
        // 根据过滤选项执行不同的处理操作
        return switch (handleHtmlTag.getFilterOption()) {
            case 1 -> HyResultProcessing.removeTags(data,tags);
            // TODO 过滤标签样式
            case 2 -> HyResultProcessing.cleanHtml(data,tags, null);
            case 3 -> HyResultProcessing.removeTagsButKeepContent(data,tags);
            default -> data;
        };
    }


    private static String replaceContent(String data, List<RulePropertiesVO.ReplaceContentArray> replaceContent) {
        Map<String, String> replacements = new HashMap<>();
        for (RulePropertiesVO.ReplaceContentArray item : replaceContent) {
            replacements.put(item.getFrom(), item.getTo());
        }
        return HyResultProcessing.replaceText(data, replacements);
    }

    private static String transferData(String data, RulePropertiesVO.TransferData transferData) {
        // 简繁体转换
        boolean isSimplified = transferData.getSimpleOrTraditional() == 1;
        data = HyResultProcessing.convertChinese(data, isSimplified);
        // 大小写转换
        data = HyResultProcessing.convertToPinyin(data, transferData.getUpOrLower(), transferData.getSeparator(), transferData.getUseTune());
        // TODO 拼音结果取最大长度
        return data;
    }

    private static String handleImage(String data, RulePropertiesVO.HandleImage handleImage) {
        // TODO 多张图片分隔符
        List<String> result = HyResultProcessing.extractImageUrls(data, handleImage.getFilterImage().equals(1));
        // 处理分隔符，若为空则使用默认分隔符 ###
        String imgSeparator = handleImage.getImgSeparator();
        if(imgSeparator == null || imgSeparator.isBlank()){
            imgSeparator = "###";
        }
        return String.join(imgSeparator, result);
    }

    private static String prefixOrSuffix(String data, RulePropertiesVO.PrefixOrSuffix prefixOrSuffix) {
        // TODO 内容为空则不添加

        return HyResultProcessing.addContent(data, prefixOrSuffix.getPrefix(), prefixOrSuffix.getSuffix());
    }


    private static String handleInsert(String data, RulePropertiesVO.AcqFile handleInsert) {
        // TODO 文件上传待处理
        return data;
    }

    private static int charLength(String data, Boolean charLength) {
        // TODO 方法疑惑
        return HyResultProcessing.calculateStringLength(data, !charLength);
    }

    private static String fillValue(String data, String fillValue) {
        return (data == null || data.isBlank()) ? fillValue : data;
    }

    private static String summaryLength(String data, Integer summaryLength) {
        //TODO 摘要需要返回的句子数量
        HyResultProcessing.summarizeArticle(data, 10, summaryLength);
        return data;
    }

    private static String separateWords(String data, RulePropertiesVO.SeparateWords separateWords) {
        // 将文章分割成句子
        String[] sentences = data.split("(?<=。|！|？)");
        // 计算词频
        Map<String, Integer> wordFrequencies = HyResultProcessing.getWordFrequencies(sentences);
        // 提取前指定数量的高频词
        List<String> result =  wordFrequencies.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(separateWords.getAmount())
                .map(Map.Entry::getKey)
                .toList();
        // 处理分隔符，若为空则使用默认分隔符 ###
        String wordSeparator = separateWords.getWordSeparator();
        if(wordSeparator == null || wordSeparator.isBlank()){
            wordSeparator = "###";
        }
        return String.join(wordSeparator, result);
    }














}
