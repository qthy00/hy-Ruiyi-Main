package cn.iocoder.yudao.module.cms.service.dynamicPage.impl;

import cn.iocoder.yudao.module.cms.service.dynamicPage.IDynamicPageInitData;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/22 11:21
 **/
@Component(IDynamicPageInitData.BEAN_PREFIX + PaginationDynamicPageInitData.TYPE)
public class PaginationDynamicPageInitData implements IDynamicPageInitData {

    public static final String TYPE = "Pagination";

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public String getName() {
        return "分页参数";
    }

    @Override
    public void initTemplateData(TemplateContext context, Map<String, String> parameters) {
        int pageIndex = MapUtils.getIntValue(parameters, "pi", 1);
        context.setPageIndex(pageIndex);
    }
}
