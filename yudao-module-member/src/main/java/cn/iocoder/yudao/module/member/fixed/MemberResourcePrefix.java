package cn.iocoder.yudao.module.member.fixed;


import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.module.infra.api.config.ConfigApi;
import cn.iocoder.yudao.module.member.config.MemberConfig;
import cn.iocoder.yudao.module.system.fixed.BackendContext;
import cn.iocoder.yudao.module.system.fixed.FixedConfig;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/8 03:59
 **/
@Component(FixedConfig.BEAN_PREFIX + MemberResourcePrefix.ID)
public class MemberResourcePrefix extends FixedConfig {

    public static final String ID = "member.resource.prefix";

    private static final ConfigApi configApi = SpringUtils.getBean(ConfigApi.class);

    public MemberResourcePrefix() {
        super(ID, "会员资源文件访问前缀", "", null);
    }

    public static String getValue() {
        String configValue = configApi.getConfigValueByKey(ID);
        if (StringUtils.isEmpty(configValue)) {
            return BackendContext.getValue() + MemberConfig.getResourcePrefix();
        }
        if (StringUtils.isEmpty(configValue)) {
            configValue = StringUtils.appendIfMissing(configValue, "/");
        }
        return configValue;
    }
}
