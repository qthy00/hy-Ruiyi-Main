package cn.iocoder.yudao.module.cms.service.publishPipe.impl;

import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeProp;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author Lilia
 * @Description 发布通道属性：是否生成站点地图
 * @date 2025/3/8 02:41
 **/
@Component(CmsPublishPipeProp.BEAN_PREFIX + PublishPipeProp_EnableSitemap.KEY)
public class PublishPipeProp_EnableSitemap implements CmsPublishPipeProp {

    public static final String KEY = "enableSitemap";

    @Override
    public String getKey() {
        return KEY;
    }

    @Override
    public String getName() {
        return "是否生成站点地图";
    }

    @Override
    public List<PublishPipePropUseType> getUseTypes() {
        return List.of(PublishPipePropUseType.Site);
    }

    public static boolean getValue(String publishPipeCode, Map<String, Map<String, Object>> publishPipeProps) {
        if (Objects.nonNull(publishPipeProps)) {
            String value = MapUtils.getString(publishPipeProps.get(publishPipeCode), KEY);
            return "1".equals(value);
        }
        return false;
    }
}

