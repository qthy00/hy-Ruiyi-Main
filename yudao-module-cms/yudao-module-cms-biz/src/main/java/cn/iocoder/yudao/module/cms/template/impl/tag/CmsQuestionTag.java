package cn.iocoder.yudao.module.cms.template.impl.tag;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.datasource.utils.SafeConditionParser;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.question.TagQuestionVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.content.question.CmsQuestionService;
import cn.iocoder.yudao.module.staticize.enums.TagAttrDataType;
import cn.iocoder.yudao.module.staticize.tag.AbstractListTag;
import cn.iocoder.yudao.module.staticize.tag.TagAttr;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import freemarker.core.Environment;
import freemarker.template.TemplateException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/18 10:54
 **/
@RequiredArgsConstructor
@Component
public class CmsQuestionTag extends AbstractListTag {

    public final static String TAG_NAME = "cms_question";
    public final static String NAME = "题目列表标签";
    public final static String DESC = "获取题目数据列表，内嵌`<#list DataList as question>${question.title}</#list>`遍历数据";
    public final static String ATTR_USAGE_CONTENT_ID = "题目内容ID";

    public final static String ATTR_CONTENT_ID = "contentId";

    private final CmsContentService contentService;

    private final CmsQuestionService questionService;

    @Override
    public List<TagAttr> getTagAttrs() {
        List<TagAttr> tagAttrs = super.getTagAttrs();
        tagAttrs.add(new TagAttr(ATTR_CONTENT_ID, false, TagAttrDataType.INTEGER, ATTR_USAGE_CONTENT_ID));
        return tagAttrs;
    }

    @Override
    public TagPageData prepareData(Environment env, Map<String, String> attrs, boolean page, int size, int pageIndex)
            throws TemplateException {
        long contentId = MapUtils.getLongValue(attrs, ATTR_CONTENT_ID, 0);

        LambdaQueryWrapper<CmsQuestionDO> q = new LambdaQueryWrapper<CmsQuestionDO>();
        
        if (IdUtils.validate(contentId)) {
            CmsContentDO c = this.contentService.dao().getById(contentId);
            if (ContentCopyType.isMapping(c.getCopyType())) {
                contentId = c.getCopyId();
            }
            
            q.eq(CmsQuestionDO::getContentId, contentId);
        }
        
        String condition = MapUtils.getString(attrs, TagAttr.AttrName_Condition);
        q.apply(SafeConditionParser.isSafe(condition), condition);
        q.orderByAsc(CmsQuestionDO::getParentSonOrder);
        
        Page<CmsQuestionDO> pageResult = this.questionService.dao().page(new Page<>(pageIndex, size, page), q);
        List<TagQuestionVO> dataList = pageResult.getRecords()
                .stream()
                .map(question -> BeanUtils.toBean(question, TagQuestionVO.class))
                .toList();



        return TagPageData.of(dataList, pageResult.getTotal());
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

