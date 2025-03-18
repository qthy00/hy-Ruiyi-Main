package cn.iocoder.yudao.module.cms.template.impl.func;

import cn.iocoder.yudao.module.infra.api.config.ConfigApi;
import cn.iocoder.yudao.module.staticize.func.AbstractFunc;
import freemarker.template.TemplateModelException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/18 03:27
 **/
@Component
@RequiredArgsConstructor
public class SysConfigFunction extends AbstractFunc {

    private static final String FUNC_NAME = "sysConfig";

    private static final String DESC = "获取系统参数配置值，例如：`${sysConfig('SiteApiUrl')}`";

    private static final String ARG1_NAME = "系统参数键名";

    private final ConfigApi configApi;

    @Override
    public String getFuncName() {
        return FUNC_NAME;
    }

    @Override
    public String getDesc() {
        return DESC;
    }

    @Override
    public Object exec0(Object... args) throws TemplateModelException {
        if (args.length != 1) {
            return null;
        }
        String configKey = args[0].toString();
        if (StringUtils.isBlank(configKey)) {
            return null;
        }
        return this.configApi.getConfigValueByKey(configKey);
    }

    @Override
    public List<FuncArg> getFuncArgs() {
        return List.of(new FuncArg(ARG1_NAME, FuncArgType.String, true));
    }
}
