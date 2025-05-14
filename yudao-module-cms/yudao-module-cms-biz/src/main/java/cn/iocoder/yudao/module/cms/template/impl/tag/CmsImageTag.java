package cn.iocoder.yudao.module.cms.template.impl.tag;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.framework.datasource.utils.SafeConditionParser;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.media.TagImageVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.CmsImageDO;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.content.media.CmsImageService;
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
 * @date 2025/3/18 10:54
 **/
@RequiredArgsConstructor
@Component
public class CmsImageTag extends AbstractListTag {

    public final static String TAG_NAME = "cms_image";
    public final static String NAME = "图集图片列表标签";
    public final static String DESC = "获取图集图片数据列表，内嵌`<#list DataList as image>${image.title}</#list>`遍历数据";
    public final static String ATTR_USAGE_CONTENT_ID = "图集内容ID";

    public final static String ATTR_CONTENT_ID = "contentId";

    private final CmsContentService contentService;

    private final CmsImageService imageService;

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
        String condition = MapUtils.getString(attrs, TagAttr.AttrName_Condition);

        LambdaQueryWrapper<CmsImageDO> q = new LambdaQueryWrapper<CmsImageDO>().eq(CmsImageDO::getContentId, contentId);
        q.apply(SafeConditionParser.isSafe(condition), condition);
        q.orderByAsc(CmsImageDO::getSortFlag);
        Page<CmsImageDO> pageResult = this.imageService.dao().page(new Page<>(pageIndex, size, page), q);
        TemplateContext context = FreeMarkerUtils.getTemplateContext(env);
        List<TagImageVO> dataList = pageResult.getRecords().stream().map(image -> {
            TagImageVO vo = TagImageVO.newInstance(image);
            vo.setSrc(InternalUrlUtils.getActualUrl(image.getPath(), context.getPublishPipeCode(), context.isPreview()));
            return vo;
        }).toList();
        return TagPageData.of(dataList, pageResult.getTotal());
    }

    @Override
    public Class<TagImageVO> getDataClass() {
        return TagImageVO.class;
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

