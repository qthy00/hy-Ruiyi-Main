package cn.iocoder.yudao.module.cms.template.impl.func;

import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.siteProperty.CmsSitePropertyDO;
import cn.iocoder.yudao.module.cms.dal.mysql.siteProperty.CmsSitePropertyMapper;
import cn.iocoder.yudao.module.cms.service.siteProperty.CmsSitePropertyService;
import cn.iocoder.yudao.module.staticize.FreeMarkerUtils;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import cn.iocoder.yudao.module.staticize.func.AbstractFunc;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import freemarker.core.Environment;
import freemarker.template.SimpleNumber;
import freemarker.template.SimpleScalar;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/30 17:58
 **/
@Component
@RequiredArgsConstructor
public class CmsSitePropertyFunc extends AbstractFunc {

    private static final String FUNC_NAME = "cmsSiteProperty";

    private static final String DESC = "获取根据code获取其最新站点属性值，例如：`${cmsSiteProperty(Site.siteId, 'contact')}`";

    private static final String ARG1_NAME = "站点ID";

    private static final String ARG2_NAME = "属性编码";

    private final CmsSitePropertyMapper sitePropertyMapper;

    @Override
    public String getFuncName() {
        return FUNC_NAME;
    }

    @Override
    public String getDesc() {
        return DESC;
    }

    @Override
    public List<FuncArg> getFuncArgs() {
        return List.of(new FuncArg(ARG1_NAME, FuncArgType.Long, true),
                new FuncArg(ARG2_NAME, FuncArgType.String, true));
    }


    @Override
    public Object exec0(Object... args) throws Exception {
        if (args.length != 2) {
            return StringUtils.EMPTY;
        }
        long siteId = ((SimpleNumber) args[0]).getAsNumber().longValue();
        String code = ((SimpleScalar) args[1]).getAsString();

        CmsSitePropertyDO propertyDO = sitePropertyMapper.selectOne(new LambdaQueryWrapper<CmsSitePropertyDO>()
                .eq(CmsSitePropertyDO::getSiteId, siteId)
                .eq(CmsSitePropertyDO::getPropCode, code)
                .last("limit 1"));

        if(propertyDO == null){
            return StringUtils.EMPTY;
        }

        return propertyDO.getPropValue();
    }
}
