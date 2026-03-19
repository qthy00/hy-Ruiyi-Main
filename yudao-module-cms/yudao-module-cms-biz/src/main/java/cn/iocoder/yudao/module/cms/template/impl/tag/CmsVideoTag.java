package cn.iocoder.yudao.module.cms.template.impl.tag;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.framework.datasource.utils.SafeConditionParser;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.media.TagVideoVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.CmsVideoDO;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.content.media.CmsVideoService;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import cn.iocoder.yudao.module.staticize.FreeMarkerUtils;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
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

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.INVALID_ATTR_VALUE;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/18 12:25
 **/
@RequiredArgsConstructor
@Component
public class CmsVideoTag extends AbstractListTag {

    public final static String TAG_NAME = "cms_video";
    public final static String NAME = "视频集视频列表标签";
    public final static String DESC = "获取视频集视频数据列表，内嵌`<#list DataList as video>${video.title}</#list>`遍历数据";
    public final static String ATTR_USAGE_CONTENT_ID = "视频内容ID";

    public final static String ATTR_CONTENT_ID = "contentId";

    private final CmsContentService contentService;

    private final CmsVideoService videoService;

    @Override
    public List<TagAttr> getTagAttrs() {
        List<TagAttr> tagAttrs = super.getTagAttrs();
        tagAttrs.add(new TagAttr(ATTR_CONTENT_ID, true, TagAttrDataType.INTEGER, ATTR_USAGE_CONTENT_ID));
        return tagAttrs;
    }

    @Override
    public TagPageData prepareData(Environment env, Map<String, String> attrs, boolean page, int size, int pageIndex)
            throws TemplateException {
        long contentId = MapUtils.getLongValue(attrs, ATTR_CONTENT_ID, 0);
        if (!IdUtils.validate(contentId)) {
            throw exception(INVALID_ATTR_VALUE, getTagName(), ATTR_CONTENT_ID, String.valueOf(contentId));
        }
        CmsContentDO c = this.contentService.dao().getById(contentId);
        if (ContentCopyType.isMapping(c.getCopyType())) {
            contentId = c.getCopyId();
        }

        LambdaQueryWrapper<CmsVideoDO> q = new LambdaQueryWrapper<CmsVideoDO>().eq(CmsVideoDO::getContentId, contentId);
        String condition = MapUtils.getString(attrs, TagAttr.AttrName_Condition);
        q.apply(SafeConditionParser.isSafe(condition), condition);
        q.orderByAsc(CmsVideoDO::getSortFlag);

        Page<CmsVideoDO> pageResult = this.videoService.dao().page(new Page<>(pageIndex, size, page), q);
        TemplateContext context = FreeMarkerUtils.getTemplateContext(env);
        List<TagVideoVO> dataList = pageResult.getRecords().stream().map(video -> {
            TagVideoVO vo = TagVideoVO.newInstance(video);
            video.setSrc(InternalUrlUtils.getActualUrl(video.getPath(), context.getPublishPipeCode(), context.isPreview()));
            return vo;
        }).toList();
        return TagPageData.of(dataList, pageResult.getTotal());
    }

    @Override
    public Class<TagVideoVO> getDataClass() {
        return TagVideoVO.class;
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
