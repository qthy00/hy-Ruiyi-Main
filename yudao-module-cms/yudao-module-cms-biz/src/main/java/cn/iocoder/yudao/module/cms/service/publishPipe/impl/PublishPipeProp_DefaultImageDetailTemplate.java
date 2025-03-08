package cn.iocoder.yudao.module.cms.service.publishPipe.impl;

import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeProp;
import cn.iocoder.yudao.module.cms.service.content.impl.ImageContentType;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author Lilia
 * @Description 图片集详情页默认模板
 * @date 2025/3/8 02:39
 **/
@Component(CmsPublishPipeProp.BEAN_PREFIX + PublishPipeProp_DefaultImageDetailTemplate.KEY)
public class PublishPipeProp_DefaultImageDetailTemplate implements CmsPublishPipeProp {
    public static final String KEY = DefaultDetailTemplatePropPrefix + ImageContentType.ID;

    @Override
    public String getKey() {
        return KEY;
    }

    @Override
    public String getName() {
        return "图片集详情页默认模板";
    }

    @Override
    public List<PublishPipePropUseType> getUseTypes() {
        return List.of(PublishPipePropUseType.Site);
    }
}
