package cn.iocoder.yudao.module.cms.service.property.impl;

import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description 栏目扩展模型
 * @date 2025/3/1 20:13
 **/
@Component(CmsPropertyService.BEAN_NAME_PREFIX + CatalogExtendModelProperty.ID)
public class CatalogExtendModelProperty implements CmsPropertyService {
    public final static String ID = "CatalogExtendModel";

    static UseType[] UseTypes = new UseType[] { UseType.Catalog };

    @Override
    public UseType[] getUseTypes() {
        return UseTypes;
    }

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return "栏目扩展模型";
    }

    public static String getValue(Map<String, String> catalogConfigProps) {
        return ConfigPropertyUtils.getStringValue(ID, catalogConfigProps, null);
    }
}
