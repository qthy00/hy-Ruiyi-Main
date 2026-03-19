package cn.iocoder.yudao.module.cms.service.publishPipe.impl;

import cn.iocoder.yudao.module.cms.service.content.impl.QuestionContentType;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeProp;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author Lilia
 * @Description 题目详情页默认模板
 * @date 2025/3/8 02:38
 **/
@Component(CmsPublishPipeProp.BEAN_PREFIX + PublishPipeProp_DefaultQuestionDetailTemplate.KEY)
public class PublishPipeProp_DefaultQuestionDetailTemplate implements CmsPublishPipeProp {

    public static final String KEY = DefaultDetailTemplatePropPrefix + QuestionContentType.ID;

    @Override
    public String getKey() {
        return KEY;
    }

    @Override
    public String getName() {
        return "题目详情页默认模板";
    }

    @Override
    public List<PublishPipePropUseType> getUseTypes() {
        return List.of(PublishPipePropUseType.Site);
    }
}
