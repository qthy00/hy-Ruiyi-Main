package cn.iocoder.yudao.module.spider.controller.admin.task.vo;

import cn.iocoder.yudao.module.infra.controller.admin.file.vo.file.FilePropertiesVO;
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
    private FilePropertiesVO fileImg;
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
