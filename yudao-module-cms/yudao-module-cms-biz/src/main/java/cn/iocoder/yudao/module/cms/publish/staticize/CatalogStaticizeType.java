package cn.iocoder.yudao.module.cms.publish.staticize;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.publishPipe.CmsPublishPipeDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.content.IContentType;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeProp;
import cn.iocoder.yudao.module.cms.service.template.CmsTemplateResolver;
import cn.iocoder.yudao.module.cms.utils.TemplateUtils;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import cn.iocoder.yudao.module.cms.publish.IStaticizeType;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.column.impl.CatalogType_Link;
import cn.iocoder.yudao.module.cms.service.property.impl.MaxPageOnContentPublishProperty;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
import cn.iocoder.yudao.module.cms.service.publishPipe.impl.PublishPipeProp_DefaultListTemplate;
import cn.iocoder.yudao.module.cms.service.publishPipe.impl.PublishPipeProp_IndexTemplate;
import cn.iocoder.yudao.module.cms.service.publishPipe.impl.PublishPipeProp_ListTemplate;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.service.template.CmsTemplateService;
import cn.iocoder.yudao.module.cms.template.ITemplateType;
import cn.iocoder.yudao.module.cms.template.impl.CatalogTemplateType;
import cn.iocoder.yudao.framework.common.util.io.FileExUtils;
import cn.iocoder.yudao.module.cms.utils.SiteUtils;
import cn.iocoder.yudao.module.staticize.StaticizeService;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import freemarker.template.TemplateException;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.formula.functions.T;
import org.apache.tomcat.util.bcel.Const;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.module.cms.utils.TemplateUtils.TemplateVariable_ContentType;
import static cn.iocoder.yudao.module.cms.utils.TemplateUtils.TemplateVariable_Tag;
import static cn.iocoder.yudao.module.system.async.AsyncTaskManager.addErrMessage;

/**
 * @author Lilia
 * @Description CatalogStaticizeType
 * @date 2025/2/26 20:40
 **/
@RequiredArgsConstructor
@Component(IStaticizeType.BEAN_PREFIX + CatalogStaticizeType.TYPE)
public class CatalogStaticizeType implements IStaticizeType {
    public static final String TYPE = "catalog";

    private final CmsSiteService siteService;

    private final CmsColumnService catalogService;

    private final CmsPublishPipeService publishPipeService;

    private final CmsTemplateService templateService;

    private final StaticizeService staticizeService;

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public void staticize(String dataId) {
        Long catalogId = Long.valueOf(dataId);
        if (IdUtils.validate(catalogId)) {
            CmsColumnDO catalog = this.catalogService.getCatalog(catalogId);
            if (Objects.nonNull(catalog)) {
                this.catalogStaticize(catalog);
            }
        }
    }

    public void catalogStaticize(CmsColumnDO catalog) {
        CmsSiteDO site = this.siteService.getSite(catalog.getSiteId());
        int maxPage = MaxPageOnContentPublishProperty.getValue(site.getConfigProps());
        this.catalogStaticize(catalog, maxPage);
    }

    public void catalogStaticize(CmsColumnDO catalog, int pageMax) {
        List<CmsPublishPipeDO> publishPipes = this.publishPipeService.getPublishPipeList(catalog.getSiteId());
        for (CmsPublishPipeDO pp : publishPipes) {
            if (!catalog.isStaticize()) {
                String msg = StrUtils.messageFormat("【{0}】未启用静态化的栏目跳过静态化：{1}",
                        pp.getCode(), catalog.getName());
                logger.warn(msg);
                addErrMessage(msg);
                continue;
            }
            if (!catalog.isVisible()) {
                String msg = StrUtils.messageFormat("【{0}】不可见状态的栏目跳过静态化：{1}",
                        pp.getCode(), catalog.getName());
                logger.warn(msg);
                addErrMessage(msg);
                continue;
            }
            if (CatalogType_Link.ID.equals(catalog.getCatalogType())) {
                String msg = StrUtils.messageFormat("【{0}】链接类型栏目跳过静态化：{1}",
                        pp.getCode(), catalog.getName());
                logger.warn(msg);
                addErrMessage(msg);
                continue;
            }
            this.doCatalogStaticize(catalog, pp.getCode(), pageMax);
        }
    }


    private void doCatalogStaticize(CmsColumnDO catalog, String publishPipeCode, int pageMax) {
        CmsSiteDO site = this.siteService.getSite(catalog.getSiteId());
        CmsTemplateResolver resolver = new CmsTemplateResolver(site, catalog, publishPipeCode, publishPipeService);
        String indexTemplate = resolver.getIndexTemplate();
        // 如果配置了栏目首页模板，优先生成 index 页
        if (StringUtils.isNotBlank(indexTemplate)) {
            staticizeListPage(site, catalog, null, null, indexTemplate, publishPipeCode,"index",  0);
            return;
        }
        List<String> contentTypes = catalogService.getAllowedContentTypes(catalog.getId(), catalog.getSiteId());
        Set<String> allTags = new HashSet<>();
        boolean generated = false;
        // 内容类型模板优先
        for (String ct : contentTypes) {
            String template = resolver.getTypeListTemplate(ct);

            if (StringUtils.isBlank(template)) continue;

            List<String> tags = resolver.getTagsForType(ct);

            allTags.addAll(tags);
            // 生成带筛选标签列表页面
            for (String tag : tags) {
                staticizeListPage(site, catalog, ct, tag, template, publishPipeCode,"list", pageMax);
            }
            // 生成全部（无筛选）列表页面
            staticizeListPage(site, catalog, ct, null, template, publishPipeCode,"list",  pageMax);
            generated = true;
        }

        // fallback：无类型模板时，使用通用模板
        if (!generated) {
            String defaultTemplate = resolver.getFallbackListTemplate();
            if (StringUtils.isBlank(defaultTemplate)) {
                String err = StrUtils.messageFormat("栏目 [{}] 未配置任何有效的内容模板，静态化失败", catalog.getName());
                logger.error(err);
                addErrMessage(err);
                return;
            }

            if (CollUtil.isNotEmpty(allTags)) {
                // 通用列表也可生成带筛选标签列表页面
                for (String tagName : allTags) {
                    staticizeListPage(site, catalog, null, tagName, defaultTemplate, publishPipeCode, "list", pageMax);
                }
            }
            // 生成全部（无筛选）列表页面
            staticizeListPage(site, catalog, null, null, defaultTemplate, publishPipeCode,"list", pageMax);
        }

    }

    private void staticizeListPage(CmsSiteDO site,
                                   CmsColumnDO catalog,
                                   String contentType,
                                   String tag,
                                   String templateFile,
                                   String publishPipeCode,
                                   String name,
                                   int pageMax) {
        File template = templateService.findTemplateFile(site, templateFile, publishPipeCode);
        if (template == null) {
            String err = StrUtils.messageFormat("未找到模板：{}", templateFile);
            logger.error(err);
            addErrMessage(err);
            return;
        }

        // 输出目录：如 /catalog/article_java/
        String staticSuffix = site.getStaticSuffix(publishPipeCode);
        String siteRoot = SiteUtils.getSiteRoot(site, publishPipeCode);
        String path = catalog.getClassUrl().endsWith("/") ? catalog.getClassUrl() : catalog.getClassUrl() + "/";
        String dirPath = siteRoot + path;
        FileExUtils.mkdirs(dirPath);

        String fileName = buildListFileName(name, contentType, tag);

        long s = System.currentTimeMillis();
        try {
            String templateKey = SiteUtils.getTemplateKey(site.getPath(), publishPipeCode, templateFile);
            TemplateContext ctx = new TemplateContext(templateKey, false, publishPipeCode);
            ctx.setDirectory(dirPath);
            ctx.setFirstFileName(fileName + StrUtils.DOT + staticSuffix);
            if(!"index".equals(name)){
                ctx.setOtherFileName(fileName + StrUtils.Underline + TemplateContext.PlaceHolder_PageNo + StrUtils.DOT + staticSuffix);
                ctx.setMaxPageNo(pageMax);
            }
            TemplateUtils.initGlobalVariables(site, ctx);
            ITemplateType templateType = templateService.getTemplateType(CatalogTemplateType.TypeId);
            templateType.initTemplateData(catalog.getId(), ctx, null);
            // 添加自定义变量
            ctx.getVariables().put(TemplateVariable_Tag, tag);
            ctx.getVariables().put(TemplateVariable_ContentType, contentType);

            this.staticizeService.process(ctx);
            logger.debug("[{}]栏目模板解析：{}，耗时：{}ms", publishPipeCode, catalog.getId() + "#" + catalog.getName(), (System.currentTimeMillis() - s));
        } catch (Exception e1) {
            String msg = StrUtils.messageFormat("[{0}]栏目列表页解析失败：[{1}]",
                    publishPipeCode, catalog.getId() + "#" + catalog.getName());
            logger.error(msg, e1);
            addErrMessage(msg);
        }
    }


    private void doCatalogStaticize0(CmsColumnDO catalog, String publishPipeCode, int pageMax) {
        CmsSiteDO site = this.siteService.getSite(catalog.getSiteId());
        //if (!catalog.isStaticize()) {
        //    String msg = StrUtils.messageFormat("【{0}】未启用静态化的栏目跳过静态化：{1}",
        //            publishPipeCode, catalog.getName());
        //    logger.warn(msg);
        //    addErrMessage(msg);
        //    return;
        //}
        //if (!catalog.isVisible()) {
        //    String msg = StrUtils.messageFormat("【{0}】不可见状态的栏目跳过静态化：{1}",
        //            publishPipeCode, catalog.getName());
        //    logger.warn(msg);
        //    addErrMessage(msg);
        //    return;
        //}
        //if (CatalogType_Link.ID.equals(catalog.getCatalogType())) {
        //    String msg = StrUtils.messageFormat("【{0}】链接类型栏目跳过静态化：{1}",
        //            publishPipeCode, catalog.getName());
        //    logger.warn(msg);
        //    addErrMessage(msg);
        //    return;
        //}

        String indexTemplate = PublishPipeProp_IndexTemplate.getValue(publishPipeCode, catalog.getPublishPipeProps());
        String listTemplate = PublishPipeProp_ListTemplate.getValue(publishPipeCode, catalog.getPublishPipeProps());
        if (StringUtils.isEmpty(listTemplate)) {
            listTemplate = PublishPipeProp_DefaultListTemplate.getValue(publishPipeCode, site.getPublishPipeProps()); // 取站点默认模板
        }

        File indexTemplateFile = this.templateService.findTemplateFile(site, indexTemplate, publishPipeCode);
        File listTemplateFile = this.templateService.findTemplateFile(site, listTemplate, publishPipeCode);

        if (indexTemplateFile == null && listTemplateFile == null) {
            String msg = StrUtils.messageFormat("[{0}]栏目首页模板和列表页模板未配置或不存在：{1}",
                    publishPipeCode, catalog.getId() + "#" + catalog.getName());
            logger.warn(msg);
            addErrMessage(msg);
            return;
        }

        String siteRoot = SiteUtils.getSiteRoot(site, publishPipeCode);
        String path = StrUtils.ensureTrailingSlash(catalog.getClassUrl());
        String dirPath = siteRoot + path;
        FileExUtils.mkdirs(dirPath);
        String staticSuffix = site.getStaticSuffix(publishPipeCode); // 静态化文件类型

        // 发布栏目首页
        long s = System.currentTimeMillis();
        if (Objects.nonNull(indexTemplateFile)) {
            try {
                String templateKey = SiteUtils.getTemplateKey(site.getPath(), publishPipeCode, indexTemplate);
                TemplateContext templateContext = new TemplateContext(templateKey, false, publishPipeCode);
                templateContext.setDirectory(dirPath);
                templateContext.setFirstFileName("index" + StrUtils.DOT + staticSuffix);
                // init template variables
                TemplateUtils.initGlobalVariables(site, templateContext);
                // init templateType variables
                ITemplateType templateType = templateService.getTemplateType(CatalogTemplateType.TypeId);
                templateType.initTemplateData(catalog.getId(), templateContext, null);

                // staticize
                this.staticizeService.process(templateContext);
                logger.debug("[{}]栏目首页模板解析：{}，耗时：{}ms", publishPipeCode, catalog.getId() + "#" + catalog.getName(), (System.currentTimeMillis() - s));
            } catch (IOException | TemplateException e) {
                String msg = StrUtils.messageFormat("[{0}]栏目首页解析失败：[{1}]",
                        publishPipeCode, catalog.getId() + "#" + catalog.getName());
                logger.error(msg, e);
                addErrMessage(msg);
            }
        }
        // 发布栏目列表页
        if (Objects.nonNull(listTemplateFile)) {
            s = System.currentTimeMillis();
            try {
                String templateKey = SiteUtils.getTemplateKey(site.getPath(), publishPipeCode, listTemplate);
                TemplateContext templateContext = new TemplateContext(templateKey, false, publishPipeCode);
                templateContext.setMaxPageNo(pageMax);
                templateContext.setDirectory(dirPath);
                String name = Objects.nonNull(indexTemplateFile) ? "list" : "index";
                templateContext.setFirstFileName(name + StrUtils.DOT + staticSuffix);
                templateContext.setOtherFileName(
                        name + "_" + TemplateContext.PlaceHolder_PageNo + StrUtils.DOT + staticSuffix);
                // init template variables
                TemplateUtils.initGlobalVariables(site, templateContext);
                // init templateType variables
                ITemplateType templateType = templateService.getTemplateType(CatalogTemplateType.TypeId);
                templateType.initTemplateData(catalog.getId(), templateContext, null);
                // staticize
                this.staticizeService.process(templateContext);
                logger.debug("[{}]栏目列表模板解析：{}，耗时：{}ms", publishPipeCode, catalog.getId() + "#" + catalog.getName(), (System.currentTimeMillis() - s));
            } catch (Exception e1) {
                String msg = StrUtils.messageFormat("[{0}]栏目列表页解析失败：[{1}]",
                        publishPipeCode, catalog.getId() + "#" + catalog.getName());
                logger.error(msg, e1);
                addErrMessage(msg);
            }

            // ===== 标签页静态化逻辑 =====

        }
    }

    private String buildListFileName(String name, String contentType, String tag) {
        StringBuilder sb = new StringBuilder(name);
        if (StringUtils.isNotBlank(contentType)) {
            sb.append("_").append(contentType.toLowerCase());
        }
        if (StringUtils.isNotBlank(tag)) {
            sb.append("_").append(tag.toLowerCase());
        }
        return sb.toString();
    }

}
