package cn.iocoder.yudao.module.cms.service.property.impl;

import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description 内容扩展模型
 * @date 2025/3/1 20:13
 **/
@Component(CmsPropertyService.BEAN_NAME_PREFIX + ContentExtendModelProperty.ID)
public class ContentExtendModelProperty implements CmsPropertyService {
    public final static String ID = "ContentExtendModel";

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
        return "内容扩展模型";
    }

    public static String getValue(Map<String, String> props) {
        return ConfigPropertyUtils.getStringValue(ID, props);
    }
}