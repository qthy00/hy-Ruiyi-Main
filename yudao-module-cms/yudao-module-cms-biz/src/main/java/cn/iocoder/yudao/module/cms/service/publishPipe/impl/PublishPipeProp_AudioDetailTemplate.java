package cn.iocoder.yudao.module.cms.service.publishPipe.impl;

import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeProp;
import cn.iocoder.yudao.module.cms.service.content.impl.AudioContentType;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author Lilia
 * @Description 音频集详情页模板
 * @date 2025/3/8 02:36
 **/
@Component(CmsPublishPipeProp.BEAN_PREFIX + PublishPipeProp_AudioDetailTemplate.KEY)
public class PublishPipeProp_AudioDetailTemplate implements CmsPublishPipeProp {
    public static final String KEY = DetailTemplatePropPrefix + AudioContentType.ID;

    @Override
    public String getKey() {
        return KEY;
    }

    @Override
    public String getName() {
        return "音频集详情页模板";
    }

    @Override
    public List<PublishPipePropUseType> getUseTypes() {
        return List.of(PublishPipePropUseType.Catalog);
    }
}
