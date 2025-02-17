package cn.iocoder.yudao.module.cms.config;

import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.module.cms.utils.SpringUtil;
import cn.iocoder.yudao.module.infra.api.config.ConfigApi;
import cn.iocoder.yudao.module.system.fixed.FixedConfig;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description 站点API域名地址
 * @date 2025/2/17 23:47
 **/
@Component(FixedConfig.BEAN_PREFIX + SiteApiUrl.ID)
public class SiteApiUrl extends FixedConfig{
    public static final String ID = "SiteApiUrl";

    private static final ConfigApi configApi = SpringUtil.getBean(ConfigApi.class);

    private static final String DEFAULT_VALUE = "http://localhost:38080/admin-api";

    public SiteApiUrl() {
        super(ID, "站点API域名地址", DEFAULT_VALUE, null);
    }

    public static String getValue() {
        String configValue = configApi.getConfigValueByKey(ID);
        if (StringUtils.isBlank(configValue)) {
            configValue = DEFAULT_VALUE;
        }
        return StringUtils.appendIfMissing(configValue, "/");
    }

}
