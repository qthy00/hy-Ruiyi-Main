package cn.iocoder.yudao.module.system.fixed;

import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description 站点API域名地址
 * @date 2025/2/17 23:47
 **/
@Component(FixedConfig.BEAN_PREFIX + SiteApiUrl.ID)
public class SiteApiUrl extends FixedConfig{
    public static final String ID = "cms.site.api.url";

    private static final String DEFAULT_VALUE = "http://localhost:38080/app-api/";

    public SiteApiUrl() {
        super(ID, "站点API域名地址", DEFAULT_VALUE, null);
    }

    public static String getValue() {
        return DEFAULT_VALUE;
    }

}
