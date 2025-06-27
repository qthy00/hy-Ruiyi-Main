package cn.iocoder.yudao.module.cms.service.publishPipe;

import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * @author Lilia
 * @Description 发布通道属性
 * @date 2025/2/16 16:21
 **/
public interface CmsPublishPipeProp {

    String BEAN_PREFIX = "PublishPipeProp_";

    String DetailTemplatePropPrefix = "detailTemplate_";

    String ListTemplatePropPrefix = "listTemplate_";

    String FilterTagsPropPrefix = "filterTags_";

    String DefaultDetailTemplatePropPrefix = "defaultDetailTemplate_";

    /**
     * 属性唯一标识键名
     */
    String getKey();

    /**
     * 属性名称
     */
    String getName();

    /**
     * 属性应用类型
     */
    List<PublishPipePropUseType> getUseTypes();

    /**
     * 默认值
     */
    default String getDefaultValue() {
        return StringUtils.EMPTY;
    }

    /**
     * 应用类型
     */
    enum PublishPipePropUseType {
        Site, Catalog, Content
    }
}
