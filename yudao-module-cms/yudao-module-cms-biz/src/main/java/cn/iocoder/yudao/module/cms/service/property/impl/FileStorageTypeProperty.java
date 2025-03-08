package cn.iocoder.yudao.module.cms.service.property.impl;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import cn.iocoder.yudao.module.infra.enums.FileStorageTypeConstants;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description 资源存储策略
 * @date 2025/2/16 19:26
 **/
@Component(CmsPropertyService.BEAN_NAME_PREFIX + FileStorageTypeProperty.ID)
public class FileStorageTypeProperty  implements CmsPropertyService{


    public final static String ID = "FileStorageType";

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
        return "资源存储策略";
    }

    @Override
    public String defaultValue() {
        return FileStorageTypeConstants.LOCAL;
    }

    public static String getValue(Map<String, String> props) {
        String value = ConfigPropertyUtils.getStringValue(ID, props);
        return StrUtil.isEmpty(value) ? FileStorageTypeConstants.LOCAL : value;
    }
}
