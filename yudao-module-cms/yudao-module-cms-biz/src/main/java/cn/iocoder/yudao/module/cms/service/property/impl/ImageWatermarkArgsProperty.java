package cn.iocoder.yudao.module.cms.service.property.impl;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.image.enums.WatermarkPosition;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description 图片水印参数配置
 * @date 2025/2/16 22:11
 **/
@Component(CmsPropertyService.BEAN_NAME_PREFIX + ImageWatermarkArgsProperty.ID)
public class ImageWatermarkArgsProperty implements CmsPropertyService{
    public final static String ID = "ImageWatermarkArgs";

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
        return "图片水印参数";
    }

    @Override
    public ImageWatermarkArgs defaultValue() {
        return new ImageWatermarkArgs();
    }

    @Override
    public ImageWatermarkArgs getPropValue(Map<String, String> configProps) {
        String v = MapUtils.getString(configProps, ID);
        if (StrUtil.isNotEmpty(v)) {
            return JsonUtils.parseObject(v, ImageWatermarkArgs.class);
        }
        return defaultValue();
    }

    public static ImageWatermarkArgs getValue(Map<String, String> configProps) {
        String v = MapUtils.getString(configProps, ID);
        if (StrUtil.isNotEmpty(v)) {
            return JsonUtils.parseObject(v, ImageWatermarkArgs.class);
        }
        return new ImageWatermarkArgs();
    }

    @Getter
    @Setter
    public static class ImageWatermarkArgs {

        private String image = StrUtil.EMPTY;

        private String position = WatermarkPosition.TOP_RIGHT.name();

        private float opacity = 1f;

        private float ratio = 30f;
    }
}
