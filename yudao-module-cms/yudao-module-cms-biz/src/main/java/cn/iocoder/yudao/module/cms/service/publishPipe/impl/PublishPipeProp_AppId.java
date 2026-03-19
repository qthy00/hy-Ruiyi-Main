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
 * @date 2025/2/16 16:53
 **/
@Component(CmsPublishPipeProp.BEAN_PREFIX + PublishPipeProp_AppId.KEY)
public class PublishPipeProp_AppId implements CmsPublishPipeProp{

    public static final String KEY = "appId";

    @Override
    public String getKey() {
        return KEY;
    }

    @Override
    public String getName() {
        return "建站ID";
    }

    @Override
    public List<PublishPipePropUseType> getUseTypes() {
        return List.of(PublishPipePropUseType.Site);
    }

    public static Long getValue(String publishPipeCode, Map<String, Map<String, Object>> publishPipeProps) {
        if (Objects.nonNull(publishPipeProps)) {
            return MapUtils.getLong(publishPipeProps.get(publishPipeCode), KEY);
        }
        return null;
    }
}
