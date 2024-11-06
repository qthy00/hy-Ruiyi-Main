package cn.iocoder.yudao.module.spider.controller.admin.task.vo;

import com.github.benmanes.caffeine.cache.stats.ConcurrentStatsCounter;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2024-11-06 5:40
 **/
@Data
public class GlobalSettingVO {

    private TaskRunningSetting taskRunning;
    private HttpSetting http;
    private FileImgSetting fileImg;
    private FileUploadSetting fileUpload;
    private RepeatSetting repeat;
    private ProxySetting proxy;
    private NoticeSetting notice;

    @Data
    public static class TaskRunningSetting {
        private TaskSettingCondition collect;
        private TaskSettingCondition publish;
    }

    @Data
    public static class HttpSetting {
        private String encodingType;
        private HttpSettingHeaders headers;
    }

    @Data
    public static class HttpSettingHeaders {
        private String accept;
        private String acceptLanguage;
        private String acceptEncoding;
        private String connection;
        private String cookie;
        private String userAgent;
        private String referer;
        private String timeout;
        private String autoRedirect;
    }

    @Data
    public static class FileImgSetting {
        private OtherSettingFile file;
        private WatermarkSetting watermark;
    }

    @Data
    public static class OtherSettingFile {
        private String dir;
        private String prefix;
        private String meantimeNum;
        private String blockNum;
    }

    @Data
    public static class WatermarkSetting {
        private WatermarkBaseSetting text;
        private WatermarkImgSetting img;
    }

    @Data
    public static class WatermarkBaseSetting {
        private String name;
        private String position;

    }
    @Data
    public static class WatermarkImgSetting {
        private String name;
        private String position;
        private String fileUrl;
        private Boolean isSizeLimit;
        private Integer sizeLimit;
        private Boolean isWidthLimit;
        private Integer widthLimit;
        private Boolean isHeightLimit;
        private Integer heightLimit;
        private Integer compress;
        private Integer compressScale;
        private Integer compressWidth;
        private Integer compressHeight;
        private String imgType;

    }

    @Data
    public static class FileUploadSetting {

    }

    @Data
    public static class RepeatSetting {
        private Boolean open;
        private Integer repeatNum;
        private String filterInfo;
    }

    @Data
    public static class ProxySetting {

    }

    @Data
    public static class NoticeSetting {

    }

    @Data
    public static class TaskSettingCondition {
        private Integer threadNum;
        private UrlsSetting interval;
    }

    @Data
    public static class UrlsSetting {
        private Integer start;
        private Integer end;
    }

}
