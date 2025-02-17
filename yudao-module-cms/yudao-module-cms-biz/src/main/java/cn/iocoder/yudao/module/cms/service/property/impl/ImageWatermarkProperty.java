package cn.iocoder.yudao.module.cms.service.property.impl;

import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description 是否开启图片水印
 * @date 2025/2/16 21:47
 **/
@Component(CmsPropertyService.BEAN_NAME_PREFIX + ImageWatermarkProperty.ID)
public class ImageWatermarkProperty implements CmsPropertyService{
    public final static String ID = "ImageWatermark";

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
        return "图片水印";
    }

    @Override
    public Boolean defaultValue() {
        return false;
    }

    public static boolean getValue(Map<String, String> props) {
        String value = ConfigPropertyUtils.getStringValue(ID, props);
        return YesOrNo.isYes(value.equals("true"));
    }
}
