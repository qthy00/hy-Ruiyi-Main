package cn.iocoder.yudao.module.cms.service.property.impl;

import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description 是否默认开启远程图片下载
 * @date 2025/3/1 20:14
 **/
@Component(CmsPropertyService.BEAN_NAME_PREFIX + DownloadRemoteImage.ID)
public class DownloadRemoteImage implements CmsPropertyService {
    public final static String ID = "DownloadRemoteImage";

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
        return "是否默认开启远程图片下载";
    }

    @Override
    public Boolean defaultValue() {
        return YesOrNo.NO;
    }

    public static Boolean getValue(Map<String, String> props) {
        String value = ConfigPropertyUtils.getStringValue(ID, props);
        return YesOrNo.isYes(Boolean.valueOf(value));
    }
}
