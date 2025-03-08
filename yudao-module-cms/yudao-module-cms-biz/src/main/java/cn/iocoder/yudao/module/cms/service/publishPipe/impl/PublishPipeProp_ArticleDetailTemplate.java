package cn.iocoder.yudao.module.cms.service.publishPipe.impl;

import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeProp;
import cn.iocoder.yudao.module.cms.service.content.impl.ArticleContentType;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author Lilia
 * @Description 文章详情页模板
 * @date 2025/3/8 02:35
 **/
@Component(CmsPublishPipeProp.BEAN_PREFIX + PublishPipeProp_ArticleDetailTemplate.KEY)
public class PublishPipeProp_ArticleDetailTemplate implements CmsPublishPipeProp{
    public static final String KEY = DetailTemplatePropPrefix + ArticleContentType.ID;

    @Override
    public String getKey() {
        return KEY;
    }

    @Override
    public String getName() {
        return "文章详情页模板";
    }

    @Override
    public List<PublishPipePropUseType> getUseTypes() {
        return List.of(PublishPipePropUseType.Catalog);
    }
}
