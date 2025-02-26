package cn.iocoder.yudao.module.cms.service.publishPipe.impl;

import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeProp;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/26 19:31
 **/
@Component(CmsPublishPipeProp.BEAN_PREFIX + PublishPipeProp_ContentTemplate.KEY)
public class PublishPipeProp_ContentTemplate implements CmsPublishPipeProp {

    public static final String KEY = "template";

    @Override
    public String getKey() {
        return KEY;
    }

    @Override
    public String getName() {
        return "内容自定义模板";
    }

    @Override
    public List<PublishPipePropUseType> getUseTypes() {
        return List.of(PublishPipePropUseType.Content);
    }

    public static String getValue(String publishPipeCode, Map<String, Map<String, Object>> publishPipeProps) {
        if (Objects.nonNull(publishPipeProps)) {
            return MapUtils.getString(publishPipeProps.get(publishPipeCode), KEY);
        }
        return null;
    }
}
