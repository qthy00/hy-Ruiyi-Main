package cn.iocoder.yudao.module.system.fixed;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description 站点API域名地址
 * @date 2025/2/17 23:47
 **/
@Component(FixedConfig.BEAN_PREFIX + SiteApiUrl.ID)
public class SiteApiUrl extends FixedConfig{

    @Value("${qthy.cms.server}")
    private String server;

    @Value("${server.port}")
    private String port;

    public static String DEFAULT_VALUE;

    @PostConstruct
    public void init() {
        DEFAULT_VALUE = "//" + server + ":" + port + "/app-api/";
    }

    public static final String ID = "cms.site.api.url";

    public SiteApiUrl() {
        super(ID, "站点API域名地址", DEFAULT_VALUE, null);
    }

    public static String getValue() {
        return DEFAULT_VALUE;
    }
}
