package cn.iocoder.yudao.module.spider.controller.admin.task.vo;

import io.swagger.v3.oas.models.security.SecurityScheme;
import lombok.Data;
import org.checkerframework.checker.units.qual.min;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024-10-04 14:06
 **/
@Data
public class RulePropertiesVO {
    private String ruleName;
    private Integer isFixed;
    private AcqOriginSetting originSetting;
    private AcqRule rule;
    private AcqHandleResult handleResult;
    private AcqFixedData fixedData;

    @Data
    public static class AcqOriginSetting {
        private String start;
        private String end;
        private Boolean isSetting;
    }
    @Data
    public static class AcqRule {
        private String matchRule;
        private String resultRule;
        private Boolean repeat;
        private String delimiter;
    }
    @Data
    public static class AcqHandleResult {
        private List<HandleFlowArray> handleFlow;
        private HandleHtmlTag handleHtmlTag;
        private List<ReplaceContentArray> replaceContent;
        private TransferData transferData;
        private HandleImage handleImage;
        private PrefixOrSuffix prefixOrSuffix;
        private AcqFile handleInsert;
        private Boolean charLength;
        private String fillValue;
        private Integer summaryLength;
        private SeparateWords separateWords;
        private FileDownload fileDownload;
        private ContentFilter contentFilter;
    }
    @Data
    public static class AcqFixedData {
        private String fixedString;
        private String randomString;
        private Integer randomLength;
        private RandomNumber randomNumber;
        private String randomInfo;
        private String timeFormat;
        private Integer timeStamp;
    }
    @Data
    public static class RandomNumber {
        private Integer min;
        private Integer max;
    }

    @Data
    public static class HandleFlowArray {
        private Integer value;
    }
    @Data
    public static class HandleHtmlTag {
        private String filterHtml;
        private Integer filterOption;
    }
    @Data
    public static class ReplaceContentArray {
        private String from;
        private String to;
    }
    @Data
    public static class TransferData {
        private Integer simpleOrTraditional;
        private String separator;
        private Integer upOrLower;
        private Boolean useTune;
        private Integer contentLength;
    }
    @Data
    public static class HandleImage {
        private Integer filterImage;
        private String imgSeparator;
    }
    @Data
    public static class PrefixOrSuffix {
        private String prefix;
        private String suffix;
        private Boolean noPrefixOrSuffix;
    }
    @Data
    public static class AcqFile {
        private Boolean filterInsert;
        private String content;
        private Integer fileReader;
        private Boolean noHtml;
        private String fileUrl;
    }
    @Data
    public static class SeparateWords {
        private String wordSeparator;
        private Integer amount;
    }
    @Data
    public static class FileDownload {
        private Boolean file;
        private Boolean image;
        private String dir;
        private String format;
    }
    @Data
    public static class ContentFilter {
        private String include;
        private String exclude;
        private Boolean notEmpty;
        private Boolean needFilter;
        private Integer lengthOption;
        private Integer length;

    }

}
