package cn.iocoder.yudao.module.cms.template.impl.tag;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.datasource.utils.SafeConditionParser;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.question.TagQuestionVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.cms.fixed.dict.QuestionType;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.content.question.CmsQuestionService;
import cn.iocoder.yudao.module.staticize.StaticizeConstants;
import cn.iocoder.yudao.module.staticize.enums.TagAttrDataType;
import cn.iocoder.yudao.module.staticize.tag.AbstractTag;
import cn.iocoder.yudao.module.staticize.tag.TagAttr;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import freemarker.core.Environment;
import freemarker.template.TemplateException;
import freemarker.template.TemplateModel;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/18 10:54
 **/
@RequiredArgsConstructor
@Component
public class CmsQuestionTag extends AbstractTag {

    public final static String TAG_NAME = "cms_question";
    public final static String NAME = "题目列表标签";
    public final static String DESC = "获取题目数据列表，内嵌`<#list DataList as question>${question.content}</#list>`遍历数据";
    public final static String ATTR_USAGE_CONTENT_ID = "题目内容ID";

    public final static String ATTR_CONTENT_ID = "contentId";

    private final CmsContentService contentService;

    private final CmsQuestionService questionService;

    @Override
    public List<TagAttr> getTagAttrs() {
        List<TagAttr> tagAttrs = new ArrayList<>();
        tagAttrs.add(new TagAttr(ATTR_CONTENT_ID, true, TagAttrDataType.INTEGER, ATTR_USAGE_CONTENT_ID));
        return tagAttrs;
    }

    @Override
    public Map<String, TemplateModel> execute0(Environment env, Map<String, String> attrs)
            throws TemplateException {
        long contentId = MapUtils.getLongValue(attrs, ATTR_CONTENT_ID, 0);
        if (contentId <= 0) {
            throw new TemplateException("Invalid contentId: " + contentId, env);
        }

        LambdaQueryWrapper<CmsQuestionDO> q = new LambdaQueryWrapper<CmsQuestionDO>();
        
        if (IdUtils.validate(contentId)) {
            CmsContentDO c = this.contentService.dao().getById(contentId);
            if (ContentCopyType.isMapping(c.getCopyType())) {
                contentId = c.getCopyId();
            }
            q.eq(CmsQuestionDO::getContentId, contentId);
        }
        q.orderByAsc(CmsQuestionDO::getParentSonOrder);

        List<CmsQuestionDO> list = this.questionService.dao().list(q);

        TagQuestionVO questionVO = new TagQuestionVO();
        if(CollUtil.isNotEmpty(list)){
            CmsQuestionDO first = list.getFirst();
            questionVO = BeanUtils.toBean(first, TagQuestionVO.class);
            questionVO.setType(QuestionType.getLabel(first.getType()));
            if(list.size() > 1) {
                List<TagQuestionVO.TagChildVO> children = list.stream()
                                .map(item -> {
                                    TagQuestionVO.TagChildVO child = new TagQuestionVO.TagChildVO();
                                    child.setId(item.getId());
                                    child.setOrder(item.getParentSonOrder());
                                    child.setType(QuestionType.getLabel(item.getParentSonType()));
                                    child.setContent(item.getContent());
                                    child.setOptions(item.getOptions());
                                    child.setAnswer(item.getAnswer());
                                    child.setAnalysis(item.getAnalysis());

                                    return child;
                                })
                                .toList();
                questionVO.setChildren(children);
                if(StringUtils.isNotBlank(first.getParentQuestion())) {
                    questionVO.setContent(first.getParentQuestion());
                }
            }


        }

        return  Map.of(StaticizeConstants.TemplateVariable_Data, this.wrap(env, questionVO)
        );
    }

    @Override
    public Class<TagQuestionVO> getDataClass() {
        return TagQuestionVO.class;
    }

    @Override
    public String getTagName() {
        return TAG_NAME;
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public String getDescription() {
        return DESC;
    }
}

