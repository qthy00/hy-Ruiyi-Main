package cn.iocoder.yudao.module.cms.service.publishPipe.impl;

import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeProp;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author Lilia
 * @Description 站点地图单文件url数量限制
 * @date 2025/3/8 02:53
 **/
@Component(CmsPublishPipeProp.BEAN_PREFIX + PublishPipeProp_SitemapUrlLimit.KEY)
public class PublishPipeProp_SitemapUrlLimit implements CmsPublishPipeProp {

    public static final String KEY = "sitemapUrlLimit";

    @Override
    public String getKey() {
        return KEY;
    }

    @Override
    public String getName() {
        return "站点地图单文件url数量限制";
    }

    @Override
    public List<PublishPipePropUseType> getUseTypes() {
        return List.of(PublishPipePropUseType.Site);
    }

    public static int getValue(String publishPipeCode, Map<String, Map<String, Object>> publishPipeProps) {
        if (Objects.nonNull(publishPipeProps)) {
            String value = MapUtils.getString(publishPipeProps.get(publishPipeCode), KEY);
            if (NumberUtils.isDigits(value)) {
                return Integer.parseInt(value);
            }
        }
        return 30000;
    }
}

