package cn.iocoder.yudao.module.cms.service.property.impl;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import cn.iocoder.yudao.module.infra.dal.dataobject.file.FileConfigDO;
import cn.iocoder.yudao.module.infra.enums.FileStorageTypeConstants;
import cn.iocoder.yudao.module.infra.framework.file.core.enums.FileStorageEnum;
import cn.iocoder.yudao.module.infra.service.file.FileConfigService;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.stereotype.Component;

import java.io.Serializable;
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

    private final static FileConfigService fileConfigService = SpringUtils.getBean(FileConfigService.class);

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
    public Long defaultValue() {
        FileConfigDO config = fileConfigService.getFileConfig(true);
        return config.getId();
    }

    public static Long getValue(Map<String, String> props) {
        String value = ConfigPropertyUtils.getStringValue(ID, props);
        if (StrUtil.isEmpty(value)) {
            FileConfigDO config = fileConfigService.getFileConfig(true);
            return config.getId();
        }
        return Long.valueOf(value);
    }
}
