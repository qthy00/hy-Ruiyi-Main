package cn.iocoder.yudao.module.cms.config;

import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.module.cms.utils.SpringUtil;
import cn.iocoder.yudao.module.infra.api.config.ConfigApi;
import cn.iocoder.yudao.module.system.fixed.FixedConfig;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;
import org.apache.commons.lang3.StringUtils;

/**
 * @author Lilia
 * @Description 模板文件后缀名，默认：.template.html
 * @date 2025/2/17 23:34
 **/
@Component(FixedConfig.BEAN_PREFIX + TemplateSuffix.ID)
public class TemplateSuffix extends FixedConfig{

    private static final ConfigApi configApi = SpringUtil.getBean(ConfigApi.class);

    public static final String ID = "CMSTemplateSuffix";


    private static final String DEFAULT_VALUE = ".template.html";

    public TemplateSuffix() {
        super(ID, "模板后缀名", DEFAULT_VALUE, null);
    }

    public static String getValue() {
        String configValue = configApi.getConfigValueByKey(ID);
        if (StringUtils.isBlank(configValue)) {
            configValue = DEFAULT_VALUE;
        }
        return configValue;
    }
}
