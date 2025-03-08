package cn.iocoder.yudao.module.cms.service.publishPipe.impl;

import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeProp;
import cn.iocoder.yudao.module.cms.service.content.impl.ImageContentType;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author Lilia
 * @Description 图片集详情页模板
 * @date 2025/3/8 02:42
 **/
@Component(CmsPublishPipeProp.BEAN_PREFIX + PublishPipeProp_ImageDetailTemplate.KEY)
public class PublishPipeProp_ImageDetailTemplate implements CmsPublishPipeProp {

    public static final String KEY = DetailTemplatePropPrefix + ImageContentType.ID;

    @Override
    public String getKey() {
        return KEY;
    }

    @Override
    public String getName() {
        return "图片集详情页模板";
    }

    @Override
    public List<PublishPipePropUseType> getUseTypes() {
        return List.of(PublishPipePropUseType.Catalog);
    }
}

