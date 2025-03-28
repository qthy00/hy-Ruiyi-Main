package cn.iocoder.yudao.module.cms.service.property.impl;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description 资源存储策略参数
 * @date 2025/2/28 00:10
 **/
@Component(CmsPropertyService.BEAN_NAME_PREFIX + FileStorageArgsProperty.ID)
public class FileStorageArgsProperty implements CmsPropertyService {

    public final static String ID = "FileStorageArgs";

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
        return "资源存储策略参数";
    }

    @Override
    public FileStorageArgs defaultValue() {
        return new FileStorageArgs();
    }

    @Override
    public FileStorageArgs getPropValue(Map<String, String> configProps) {
        String v = MapUtils.getString(configProps, getId());
        if (StringUtils.isNotEmpty(v)) {
            return JsonUtils.parseObject(v, FileStorageArgs.class);
        }
        return defaultValue();
    }

    public static FileStorageArgs getValue(Map<String, String> props) {
        String v = MapUtils.getString(props, ID);
        if (StringUtils.isNotEmpty(v)) {
            return JsonUtils.parseObject(v, FileStorageArgs.class);
        }
        return new FileStorageArgs();
    }

    @Getter
    @Setter
    public static class FileStorageArgs {

        private String accessKey;

        private String accessSecret;

        private String endpoint;

        private String bucket;

        private String pipeline;

        private String domain;
    }
}
