package cn.iocoder.yudao.module.cms.service.publishPipe.impl;

import cn.iocoder.yudao.module.cms.fixed.dict.StaticSuffix;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeProp;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/16 16:26
 **/
@Component(CmsPublishPipeProp.BEAN_PREFIX + PublishPipeProp_StaticSuffix.KEY)
public class PublishPipeProp_StaticSuffix implements CmsPublishPipeProp {

    public static final String KEY = "staticSuffix";

    private static final String DEFAULT_VALUE = StaticSuffix.SHTML;

    @Override
    public String getKey() {
        return KEY;
    }

    @Override
    public String getName() {
        return "静态文件类型";
    }

    @Override
    public String getDefaultValue() {
        return DEFAULT_VALUE;
    }

    @Override
    public List<PublishPipePropUseType> getUseTypes() {
        return List.of(PublishPipePropUseType.Site, PublishPipePropUseType.Catalog);
    }

    public static String getValue(String publishPipeCode, Map<String, Map<String, Object>> publishPipeProps) {
        String v = null;
        if (Objects.nonNull(publishPipeProps)) {
            v = MapUtils.getString(publishPipeProps.get(publishPipeCode), KEY);
        }
        return Objects.requireNonNullElse(v, DEFAULT_VALUE);
    }

}
