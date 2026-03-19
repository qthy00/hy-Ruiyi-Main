package cn.iocoder.yudao.module.cms.template;

import cn.iocoder.yudao.module.staticize.core.TemplateContext;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/26 17:13
 **/
public interface ITemplateType {

    /**
     * Bean名称前缀
     */
    String BEAN_NAME_PREFIX = "TemplateType_";

    /**
     * 模板类型唯一标识
     */
    String getId();

    /**
     * 初始化当前模板类型的上下文变量
     *
     * @param dataId
     * @param context
     */
    default void initTemplateData(Object dataId, TemplateContext context, Long catalogId) {

    }
}
