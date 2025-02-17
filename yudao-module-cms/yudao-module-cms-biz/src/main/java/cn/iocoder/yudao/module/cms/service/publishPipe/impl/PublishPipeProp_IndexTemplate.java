package cn.iocoder.yudao.module.cms.service.publishPipe.impl;

import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeProp;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author Lilia
 * @Description 发布通道属性：首页模板
 * @date 2025/2/16 16:24
 **/
@Component(CmsPublishPipeProp.BEAN_PREFIX + PublishPipeProp_IndexTemplate.KEY)
public class PublishPipeProp_IndexTemplate implements CmsPublishPipeProp {
    public static final String KEY = "indexTemplate";

    @Override
    public String getKey() {
        return KEY;
    }

    @Override
    public String getName() {
        return "首页模板";
    }

    @Override
    public List<PublishPipePropUseType> getUseTypes() {
        return List.of(PublishPipePropUseType.Site, PublishPipePropUseType.Catalog);
    }

    public static String getValue(String publishPipeCode, Map<String, Map<String, Object>> publishPipeProps) {
        if (Objects.nonNull(publishPipeProps)) {
            return MapUtils.getString(publishPipeProps.get(publishPipeCode), KEY);
        }
        return null;
    }
}
