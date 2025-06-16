package cn.iocoder.yudao.module.cms.template.impl;

import cn.iocoder.yudao.framework.common.util.object.ObjectUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.content.ContentTagConvert;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.template.ITemplateType;
import cn.iocoder.yudao.module.cms.utils.ReflectASMUtils;

import cn.iocoder.yudao.module.cms.utils.TemplateUtils;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import cn.iocoder.yudao.module.cms.fixed.dict.ContentAttribute;

import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/26 17:29
 **/
@RequiredArgsConstructor
@Component(ITemplateType.BEAN_NAME_PREFIX + ContentTemplateType.TypeId)
public class ContentTemplateType implements ITemplateType {

    public final static String TypeId = "Content";

    @Resource
    private CmsContentService contentService;

    @Resource
    private CmsSiteService siteService;

    @Resource
    private CmsColumnService catalogService;


    @Override
    public String getId() {
        return TypeId;
    }

    @Override
    public void initTemplateData(Object dataId, TemplateContext context, Long catalogId) {
        CmsContentDO content = contentService.dao().getById(ObjectUtils.toLong(dataId));
        if (StrUtils.isNotEmpty(content.getImages())) {
            content.setLogo(content.getImages().getFirst());
        }
        Map<String, Object> contentMap = ReflectASMUtils.beanToMap(content);
        String link = contentService.getContentLink(content, 1,
                context.getPublishPipeCode(), context.isPreview(),catalogId);
        contentMap.put(TemplateUtils.TemplateVariable_OBJ_Link, link);
        contentMap.put("attributes", ContentAttribute.convertStr(content.getAttributes()));
        contentMap.put("tags", ContentTagConvert.convertTag(content.getTags()));
        context.getVariables().put(TemplateUtils.TemplateVariable_Content, contentMap);

        CmsSiteDO site = this.siteService.getSite(content.getSiteId());
        CmsColumnDO catalog = this.catalogService.getCatalog(catalogId);
        TemplateUtils.addCatalogVariables(site, catalog, context);
    }
}
