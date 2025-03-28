package cn.iocoder.yudao.module.cms.service.publishPipe.impl;

import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeProp;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author Lilia
 * @Description 发布通道属性：栏目列表页模板
 * @date 2025/2/26 16:18
 **/
@Component(CmsPublishPipeProp.BEAN_PREFIX + PublishPipeProp_ListTemplate.KEY)
public class PublishPipeProp_ListTemplate implements CmsPublishPipeProp {

    public static final String KEY = "listTemplate";

    @Override
    public String getKey() {
        return KEY;
    }

    @Override
    public String getName() {
        return "列表页模板";
    }

    @Override
    public List<PublishPipePropUseType> getUseTypes() {
        return List.of(PublishPipePropUseType.Catalog);
    }

    public static String getValue(String publishPipeCode, Map<String, Map<String, Object>> publishPipeProps) {
        if (Objects.nonNull(publishPipeProps)) {
            return MapUtils.getString(publishPipeProps.get(publishPipeCode), KEY);
        }
        return null;
    }
}
