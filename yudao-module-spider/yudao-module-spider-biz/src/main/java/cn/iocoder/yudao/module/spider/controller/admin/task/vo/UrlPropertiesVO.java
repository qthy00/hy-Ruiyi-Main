package cn.iocoder.yudao.module.spider.controller.admin.task.vo;

import lombok.Data;

/**
 * @author Lilia
 * @Description url规则的属性VO
 * @date 2024-10-31 6:01
 **/
@Data
public class UrlPropertiesVO {

    private String ruleName;

    private String urls;
    private Boolean contentPage;
    private String urlsRule;
    private String sewUrl;
    private UrlsSetting urlsSetting;
    private UrlsFilter urlsFilter;

    @Data
    public static class UrlsSetting {
        private String start;
        private String end;
    }

    @Data
    public static class UrlsFilter {
        private String include;
        private String exclude;
    }

}