package cn.iocoder.yudao.module.cms.service.advertisement.impl;

import cn.iocoder.yudao.module.cms.service.advertisement.IAdvertisementType;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/27 17:18
 **/
@Component(IAdvertisementType.BEAN_NAME_PREFIX + ImageAdvertisementType.ID)
public class ImageAdvertisementType implements IAdvertisementType {

    public static final String ID = "image";

    public static final  String NAME = "图片";

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return NAME;
    }
}
