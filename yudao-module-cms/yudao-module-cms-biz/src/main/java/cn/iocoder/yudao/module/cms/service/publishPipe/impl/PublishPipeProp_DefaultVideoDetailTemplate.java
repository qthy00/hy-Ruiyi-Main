package cn.iocoder.yudao.module.cms.service.publishPipe.impl;

import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeProp;
import cn.iocoder.yudao.module.cms.service.content.impl.VideoContentType;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author Lilia
 * @Description 视频集详情页默认模板
 * @date 2025/3/8 02:40
 **/
@Component(CmsPublishPipeProp.BEAN_PREFIX + PublishPipeProp_DefaultVideoDetailTemplate.KEY)
public class PublishPipeProp_DefaultVideoDetailTemplate implements CmsPublishPipeProp {
    public static final String KEY = DefaultDetailTemplatePropPrefix + VideoContentType.ID;

    @Override
    public String getKey() {
        return KEY;
    }

    @Override
    public String getName() {
        return "视频集详情页默认模板";
    }

    @Override
    public List<PublishPipePropUseType> getUseTypes() {
        return List.of(PublishPipePropUseType.Site);
    }
}

