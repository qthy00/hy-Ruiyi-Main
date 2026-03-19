package cn.iocoder.yudao.module.cms.template.impl.tag;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsContentRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.contentRela.CmsContentRelaDO;
import cn.iocoder.yudao.module.cms.dal.mysql.contentRela.CmsContentRelaMapper;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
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

/**
 * @author Lilia
 * @Description 相关内容标签
 * @date 2025/3/3 10:48
 **/
@Component
@RequiredArgsConstructor
public class CmsContentRelaTag extends AbstractListTag {

    public final static String TAG_NAME = "cms_content_rela";
    public final static String NAME = "相关内容标签";
    public final static String DESC = "相关内容标签，内嵌`<#list DataList as content>${content.name}</#list>`遍历数据";
    public final static String ATTR_USAGE_CONTENT_ID = "内容ID";

    public final static String ATTR_CONTENT_ID = "contentId";

    public final static String ATTR_CATALOG_ID = "catalogId";

    private final CmsContentRelaMapper contentRelaMapper;

    private final CmsContentService contentService;

    @Override
    public List<TagAttr> getTagAttrs() {
        List<TagAttr> tagAttrs = super.getTagAttrs();
        tagAttrs.add(new TagAttr(ATTR_CONTENT_ID, true, TagAttrDataType.INTEGER, ATTR_USAGE_CONTENT_ID));
        return tagAttrs;
    }

    @Override
    public TagPageData prepareData(Environment env, Map<String, String> attrs, boolean page, int size, int pageIndex)
            throws TemplateException {
        long contentId = MapUtils.getLongValue(attrs, ATTR_CONTENT_ID);
        Long catalogId = MapUtils.getLongValue(attrs, ATTR_CATALOG_ID);
        if (!IdUtils.validate(contentId)) {
            throw new TemplateException("Invalid content id: " + contentId, env);
        }
        TemplateContext context = FreeMarkerUtils.getTemplateContext(env);
        Page<CmsContentRelaDO> pageResult = contentRelaMapper.selectPage(new Page<>(pageIndex, size, page),
                new LambdaQueryWrapper<CmsContentRelaDO>().eq(CmsContentRelaDO::getContentId, contentId));
        if (!pageResult.getRecords().isEmpty()) {
            List<Long> contentIds = pageResult.getRecords().stream().map(CmsContentRelaDO::getRelaContentId).toList();
            List<CmsContentDO> contents = this.contentService.dao().lambdaQuery().in(CmsContentDO::getId, contentIds).list();
            List<CmsContentRespVO> result = contents.stream().map(c -> {
                CmsContentRespVO dto = CmsContentRespVO.newInstance(c, context.getPublishPipeCode(), context.isPreview());
                dto.setLink(this.contentService.getContentLink(c, 1,
                        context.getPublishPipeCode(), context.isPreview(), catalogId));
                return dto;
            }).toList();
            return TagPageData.of(result, page ? pageResult.getTotal() : result.size());
        } else {
            return TagPageData.of(List.of(), 0);
        }
    }

    @Override
    public Class<CmsContentRespVO> getDataClass() {
        return CmsContentRespVO.class;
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
