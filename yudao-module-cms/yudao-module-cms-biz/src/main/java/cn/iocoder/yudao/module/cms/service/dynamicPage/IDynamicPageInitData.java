package cn.iocoder.yudao.module.cms.service.dynamicPage;

import cn.iocoder.yudao.module.staticize.core.TemplateContext;

import java.util.Map;

/**
 * @author Lilia
 * @Description 动态页面初始化数据接口
 * @date 2025/2/22 11:21
 **/
public interface IDynamicPageInitData {

    String BEAN_PREFIX = "DynamicPageInitData.";

    void initTemplateData(TemplateContext context, Map<String, String> parameters);

    String getType();

    String getName();
}
