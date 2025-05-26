package cn.iocoder.yudao.module.cms.template.impl.tag;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.cms.controller.admin.comment.vo.CommentPageReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CmsCommentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.enums.CommentConstants;
import cn.iocoder.yudao.module.cms.fixed.dict.CommentAuditStatus;
import cn.iocoder.yudao.module.cms.service.comment.CmsCommentService;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.staticize.FreeMarkerUtils;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import cn.iocoder.yudao.module.staticize.enums.TagAttrDataType;
import cn.iocoder.yudao.module.staticize.tag.AbstractListTag;
import cn.iocoder.yudao.module.staticize.tag.TagAttr;
import freemarker.core.Environment;
import freemarker.template.TemplateException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/18 10:39
 **/
@Component
@RequiredArgsConstructor
public class CmsCommentTag extends AbstractListTag {

    public final static String TAG_NAME = "cms_comment";
    public final static String NAME = "评论列表标签";
    public final static String DESC = "获取评论数据列表，内嵌`<#list DataList as comment>${comment.name}</#list>`遍历数据";
    public final static String ATTR_USAGE_UID = "用户ID";
    public final static String ATTR_USAGE_TYPE = "来源类型";

    public final static String ATTR_UID = "uid";
    public final static String ATTR_TYPE = "type";


    private final CmsCommentService cmsCommentService;

    private final CmsContentService contentService;

    @Override
    public List<TagAttr> getTagAttrs() {
        List<TagAttr> tagAttrs = super.getTagAttrs();
        tagAttrs.add(new TagAttr(ATTR_UID, true, TagAttrDataType.INTEGER, ATTR_USAGE_UID));
        tagAttrs.add(new TagAttr(ATTR_TYPE, false, TagAttrDataType.STRING, ATTR_USAGE_TYPE, CommentConstants.COMMENT_SOURCE_TYPE));
        return tagAttrs;
    }

    @Override
    public TagPageData prepareData(Environment env, Map<String, String> attrs, boolean page, int size, int pageIndex) throws TemplateException {
        String uid = MapUtils.getString(attrs, ATTR_UID);
        String sourceType = attrs.get(ATTR_TYPE);

        CommentPageReqVO pageReqVO = new CommentPageReqVO()
                .setAuditStatus(CommentAuditStatus.PASSED)
                .setSourceType(sourceType)
                .setUid(uid);
        pageReqVO.setPageNo(pageIndex).setPageSize(size);
        PageResult<CmsCommentDO> pageResult = this.cmsCommentService.getCommentPage(pageReqVO);
        if (pageResult.getList().isEmpty()) {
            return TagPageData.of(List.of(), 0);
        }
        //List<Long> contentIds = pageResult.getList().stream().map(c -> Long.valueOf(c.getSourceId())).toList();
        //Map<String, CmsContentDO> contents = this.contentService.dao()
        //        .listByIds(contentIds)
        //        .stream()
        //        .collect(Collectors.toMap(c -> c.getId().toString(), c -> c));
        TemplateContext context = FreeMarkerUtils.getTemplateContext(env);
        pageResult.getList().forEach(comment -> {
            //CmsContentDO content = contents.get(comment.getSourceId());
            //if (content != null) {
            //    comment.setSourceTitle(content.getTitle());
            //    String contentLink = this.contentService.getContentLink(content, 1,
            //            context.getPublishPipeCode(), context.isPreview());
            //    comment.setSourceUrl(contentLink);
            //}
        });
        return TagPageData.of(pageResult.getList(), pageResult.getTotal());
    }

    @Override
    public Class<CmsCommentDO> getDataClass() {
        return CmsCommentDO.class;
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
