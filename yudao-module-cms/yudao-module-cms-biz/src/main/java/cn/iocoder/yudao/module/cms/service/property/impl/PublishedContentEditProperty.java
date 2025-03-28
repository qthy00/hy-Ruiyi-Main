package cn.iocoder.yudao.module.cms.service.property.impl;

import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description 是否允许编辑已发布内容
 * @date 2025/3/1 20:27
 **/
@Component(CmsPropertyService.BEAN_NAME_PREFIX + PublishedContentEditProperty.ID)
public class PublishedContentEditProperty implements CmsPropertyService {

    public final static String ID = "PublishedContentEdit";

    static UseType[] UseTypes = new UseType[] { UseType.Site };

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
        return "是否允许编辑已发布内容";
    }

    @Override
    public Boolean defaultValue() {
        return YesOrNo.YES;
    }

    public static boolean getValue(Map<String, String> props) {
        String v = ConfigPropertyUtils.getStringValue(ID, props);
        boolean value = YesOrNo.isYes(Boolean.valueOf(v));
        if (StringUtils.isEmpty(v)) {
            value = true;
        }
        return value;
    }
}
