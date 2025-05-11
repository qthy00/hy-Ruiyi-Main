package cn.iocoder.yudao.module.cms.publish.staticize;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.publishPipe.CmsPublishPipeDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.utils.TemplateUtils;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import cn.iocoder.yudao.module.cms.publish.IContentPathRule;
import cn.iocoder.yudao.module.cms.publish.IStaticizeType;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeProp;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
import cn.iocoder.yudao.module.cms.service.publishPipe.impl.PublishPipeProp_ContentTemplate;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.service.template.CmsTemplateService;
import cn.iocoder.yudao.module.cms.template.ITemplateType;
import cn.iocoder.yudao.module.cms.template.impl.ContentTemplateType;
import cn.iocoder.yudao.module.cms.utils.ContentCoreUtils;
import cn.iocoder.yudao.module.cms.utils.ContentUtils;
import cn.iocoder.yudao.module.cms.utils.SiteUtils;
import cn.iocoder.yudao.module.staticize.StaticizeService;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import freemarker.template.TemplateException;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Objects;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/26 20:45
 **/
@RequiredArgsConstructor
@Component(IStaticizeType.BEAN_PREFIX + ContentStaticizeType.TYPE)
public class ContentStaticizeType implements IStaticizeType {

    public static final String TYPE = "content";
    @Resource
    private CmsSiteService siteService;
    @Resource
    private CmsColumnService catalogService;
    @Resource
    private CmsPublishPipeService publishPipeService;
    @Resource
    private CmsTemplateService templateService;
    @Resource
    private StaticizeService staticizeService;
    @Resource
    private CmsContentService contentService;
    

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public void staticize(String dataId) {
        Long contentId = Long.valueOf(dataId);
        if (IdUtils.validate(contentId)) {
            CmsContentDO content = contentService.dao().getById(contentId);
            if (Objects.nonNull(content)) {
                contentStaticize(content);
            }
        }
    }

    public void contentStaticize(CmsContentDO cmsContent) {
        List<CmsPublishPipeDO> publishPipes = publishPipeService.getPublishPipeList(cmsContent.getSiteId());
        // 发布内容
        for (CmsPublishPipeDO pp : publishPipes) {
            doContentStaticize(cmsContent, pp.getCode());
            // 内容扩展模板静态化
            doContentExStaticize(cmsContent, pp.getCode());
        }
    }

    private void doContentStaticize(CmsContentDO content, String publishPipeCode) {
        CmsSiteDO site = siteService.getSite(content.getSiteId());
        CmsColumnDO catalog = catalogService.getCatalog(content.getCatalogId());
        // 栏目未开启静态化，直接跳过
        if (!catalog.isStaticize()) {
            logger.warn("[ {} ]栏目设置不静态化[ {}#{} ]：{}", publishPipeCode, site.getName(),
                    catalog.getName(), content.getTitle());
            return;
        }
        // 标题内容不需要静态化
        if (content.isLinkContent()) {
            logger.warn("[ {} ]标题内容不需要静态化[ {}#{} ]：{}", publishPipeCode, site.getName(),
                    catalog.getName(), content.getTitle());
            return;
        }
        final String detailTemplate = getDetailTemplate(site, catalog, content, publishPipeCode);
        File templateFile = templateService.findTemplateFile(site, detailTemplate, publishPipeCode);
        if (templateFile == null) {
            logger.warn(AsyncTaskManager.addErrMessage(
                    StrUtils.messageFormat("[ {0} ]内容模板未设置或文件不存在[ {1}#{2} ]：{3}",
                            publishPipeCode, site.getName(), catalog.getName(), content.getTitle())));
            return;
        }
        try {
            long s = System.currentTimeMillis();
            // 自定义模板上下文
            String templateKey = SiteUtils.getTemplateKey(site.getPath(), publishPipeCode, detailTemplate);
            TemplateContext templateContext = new TemplateContext(templateKey, false, publishPipeCode);
            // init template data mode
            TemplateUtils.initGlobalVariables(site, templateContext);
            // init templateType data to data mode
            ITemplateType templateType = templateService.getTemplateType(ContentTemplateType.TypeId);
            templateType.initTemplateData(content.getId(), templateContext);
            // 静态化文件地址
            setContentStaticPath(site, catalog, content, templateContext);
            // 静态化
            staticizeService.process(templateContext);
            logger.debug("[ {} ]内容详情页模板解析[ {}#{} ]：{}，耗时：{}ms", publishPipeCode, site.getName(),
                    catalog.getName(), content.getTitle(), (System.currentTimeMillis() - s));
        } catch (TemplateException | IOException e) {
            logger.error(AsyncTaskManager.addErrMessage(StrUtils.messageFormat("[{0}]内容详情页解析失败：[{1}]{2}",
                    publishPipeCode, catalog.getName(), content.getTitle())), e);
        }
    }

    private void setContentStaticPath(CmsSiteDO site, CmsColumnDO catalog, CmsContentDO content, TemplateContext context) {
        String siteRoot = SiteUtils.getSiteRoot(site, context.getPublishPipeCode());
        // 静态路径（独立路径）不为空，则直接使用
        if (StringUtils.isNotBlank(content.getStaticPath())) {
            String dir = "";
            String filename = content.getStaticPath();
            if (filename.contains("/")) {
                int index = filename.lastIndexOf("/");
                dir = filename.substring(0, index + 1);
                filename = filename.substring(index + 1);
            }
            context.setDirectory(siteRoot + dir);
            String name = filename;
            String suffix;
            if (filename.contains(".")) {
                int index = filename.lastIndexOf(".");
                name = filename.substring(0, index);
                suffix = filename.substring(index);
            }else{
                suffix = site.getStaticSuffix(context.getPublishPipeCode());
                filename = name + StrUtils.DOT + suffix;
            }
            context.setFirstFileName(filename);
            context.setOtherFileName(name + "_" + TemplateContext.PlaceHolder_PageNo + suffix);
        } else {
            IContentPathRule rule = ContentCoreUtils.getContentPathRule(catalog.getDetailNameRule());
            String path = Objects.isNull(rule) ? catalog.getClassUrl() : rule.getDirectory(site, catalog, content);
            context.setDirectory(siteRoot + path);
            String suffix = site.getStaticSuffix(context.getPublishPipeCode());
            context.setFirstFileName(content.getId() + StrUtils.DOT + suffix);
            context.setOtherFileName(
                    content.getId()+ "_" + TemplateContext.PlaceHolder_PageNo + StrUtils.DOT + suffix);
        }
    }

    private void doContentExStaticize(CmsContentDO content, String publishPipeCode) {
        CmsSiteDO site = siteService.getSite(content.getSiteId());
        CmsColumnDO catalog = catalogService.getCatalog(content.getCatalogId());
        if (!catalog.isStaticize()) {
            logger.warn("[{}]栏目设置不静态化[{}#{}]：{}", publishPipeCode, site.getName(), catalog.getName(), content.getTitle());
            return; // 不静态化直接跳过
        }
        if (content.isLinkContent()) {
            logger.warn("[{}]标题内容不需要静态化[ {}#{} ]：{}", publishPipeCode, site.getName(), catalog.getName(), content.getTitle());
            return; // 标题内容不需要静态化
        }
        String exTemplate = ContentUtils.getContentExTemplate(content, catalog, publishPipeCode);
        if (StrUtils.isEmpty(exTemplate)) {
            return; // 未设置扩展模板直接跳过
        }
        File templateFile = templateService.findTemplateFile(site, exTemplate, publishPipeCode);
        if (templateFile == null) {
            logger.warn("[{}]内容扩展模板未设置或文件不存在[ {}#{} ]：{}", publishPipeCode, site.getName(), catalog.getName(), content.getTitle());
            return;
        }
        try {
            long s = System.currentTimeMillis();
            // 自定义模板上下文
            String templateKey = SiteUtils.getTemplateKey(site.getPath(), publishPipeCode, exTemplate);
            TemplateContext templateContext = new TemplateContext(templateKey, false, publishPipeCode);
            // init template datamode
            TemplateUtils.initGlobalVariables(site, templateContext);
            // init templateType data to datamode
            ITemplateType templateType = templateService.getTemplateType(ContentTemplateType.TypeId);
            templateType.initTemplateData(content.getId(), templateContext);
            // 静态化文件地址
            String siteRoot = SiteUtils.getSiteRoot(site, publishPipeCode);
            IContentPathRule rule = ContentCoreUtils.getContentPathRule(catalog.getDetailNameRule());
            String dir = rule.getDirectory(site, catalog, content);
            templateContext.setDirectory(siteRoot + dir);
            String fileName = ContentUtils.getContextExFileName(content.getId(), site.getStaticSuffix(publishPipeCode));
            templateContext.setFirstFileName(fileName);
            // 静态化
            staticizeService.process(templateContext);
            logger.debug("[{}]内容扩展模板解析[ {}#{} ]：{}，耗时：{}ms", publishPipeCode, site.getName(),
                    catalog.getName(), content.getTitle(), (System.currentTimeMillis() - s));
        } catch (TemplateException | IOException e) {
            logger.error(AsyncTaskManager.addErrMessage(StrUtils.messageFormat("[{0}] 内容扩展模板解析失败 [{1}#{2}]：{3}",
                    publishPipeCode, site.getName(), catalog.getName(), content.getTitle())), e);
        }
    }

    private String getDetailTemplate(CmsSiteDO site, CmsColumnDO catalog, CmsContentDO content, String publishPipeCode) {
        String detailTemplate = PublishPipeProp_ContentTemplate.getValue(publishPipeCode, content.getPublishPipeProps());
        if (StringUtils.isEmpty(detailTemplate)) {
            // 无内容独立模板取栏目配置
            detailTemplate = publishPipeService.getPublishPipePropValue(
                    CmsPublishPipeProp.DetailTemplatePropPrefix + content.getContentType(), publishPipeCode,
                    catalog.getPublishPipeProps());
            if (StringUtils.isEmpty(detailTemplate)) {
                // 无栏目配置取站点默认模板配置
                detailTemplate = publishPipeService.getPublishPipePropValue(
                        CmsPublishPipeProp.DefaultDetailTemplatePropPrefix + content.getContentType(), publishPipeCode,
                        site.getPublishPipeProps());
            }
        }
        return detailTemplate;
    }
}
