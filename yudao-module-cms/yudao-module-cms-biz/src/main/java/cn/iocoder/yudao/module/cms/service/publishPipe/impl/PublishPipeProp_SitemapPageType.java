package cn.iocoder.yudao.module.cms.service.publishPipe.impl;

import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeProp;
import cn.iocoder.yudao.module.cms.fixed.dict.SitemapPageType;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/8 02:49
 **/
@Component(CmsPublishPipeProp.BEAN_PREFIX + PublishPipeProp_SitemapPageType.KEY)
public class PublishPipeProp_SitemapPageType implements CmsPublishPipeProp {

    public static final String KEY = "sitemapPageType";

    @Override
    public String getKey() {
        return KEY;
    }

    @Override
    public String getName() {
        return "站点地图页面类型";
    }

    @Override
    public List<PublishPipePropUseType> getUseTypes() {
        return List.of(PublishPipePropUseType.Site);
    }

    public static String getValue(String publishPipeCode, Map<String, Map<String, Object>> publishPipeProps) {
        if (Objects.nonNull(publishPipeProps)) {
            return MapUtils.getString(publishPipeProps.get(publishPipeCode), KEY, SitemapPageType.PC);
        }
        return SitemapPageType.PC;
    }
}
