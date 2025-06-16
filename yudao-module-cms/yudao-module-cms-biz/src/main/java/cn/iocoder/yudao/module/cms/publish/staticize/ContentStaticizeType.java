package cn.iocoder.yudao.module.cms.publish.staticize;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsQuestionAssignDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.publishPipe.CmsPublishPipeDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsQuestionAssignMapper;
import cn.iocoder.yudao.module.cms.utils.TemplateUtils;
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
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import freemarker.template.TemplateException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.module.system.async.AsyncTaskManager.addErrMessage;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/26 20:45
 **/
@RequiredArgsConstructor
@Component(IStaticizeType.BEAN_PREFIX + ContentStaticizeType.TYPE)
public class ContentStaticizeType implements IStaticizeType {

    public static final String TYPE = "content";

    private final CmsSiteService siteService;

    private final CmsColumnService catalogService;

    private final CmsPublishPipeService publishPipeService;

    private final CmsTemplateService templateService;

    private final StaticizeService staticizeService;

    private final CmsContentService contentService;

    private final CmsQuestionAssignMapper questionAssignMapper;
    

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
        // 标题内容不需要静态化
        if (content.isLinkContent()) {
            String msg = StrUtils.messageFormat("[{0}]标题内容不需要静态化[{1}]：{2}",
                    publishPipeCode, site.getName(), content.getTitle());
            logger.warn(msg);
            addErrMessage(msg);
            return;
        }

        List<CmsQuestionAssignDO> list = questionAssignMapper.selectList(CmsQuestionAssignDO::getInfoId, content.getId());
        if (list.isEmpty()) {
            String msg = StrUtils.messageFormat("[{0}]标题内容无有效栏目[{1}]：{2}",
                    publishPipeCode, site.getName(), content.getTitle());
            logger.warn(msg);
            addErrMessage(msg);
            return;
        }

        Set<Long> categoryIds = list.stream().map(CmsQuestionAssignDO::getCategoryId).collect(Collectors.toSet());
        List<CmsColumnDO> catalogs = catalogService.getCatalogMap(categoryIds).values().stream().toList();
        boolean isMultiple = catalogs.size() > 1;

        for (CmsColumnDO catalog : catalogs){
            if (!catalog.isStaticize()) {
                String msg = StrUtils.messageFormat("[{0}]栏目设置不静态化[{1}#{2}]：{3}",
                        publishPipeCode, site.getName(), catalog.getName(), content.getTitle());
                logger.warn(msg);
                addErrMessage(msg);
                continue;
            }

            String detailTemplate = getDetailTemplate(site, catalog, content, publishPipeCode);

            processStaticPage(site, catalog, content, detailTemplate, publishPipeCode, ctx -> {
                setContentStaticPath(site, catalog, content, ctx, isMultiple);
            }, "内容详情页模板");

        }

    }

    private void setContentStaticPath(CmsSiteDO site, CmsColumnDO catalog, CmsContentDO content, TemplateContext context, boolean isMultiple) {
        String siteRoot = SiteUtils.getSiteRoot(site, context.getPublishPipeCode());
        String staticPath = content.getStaticPath();
        String suffix = site.getStaticSuffix(context.getPublishPipeCode());

        String directory;
        String name;
        String finalFileName;
        String pagedFileName;

        // 静态路径（独立路径）不为空，则直接使用
        if (StringUtils.isNotBlank(staticPath) ) {
            // 解析目录和文件名
            int index = staticPath.lastIndexOf('/');
            String dir = index >= 0 ? staticPath.substring(0, index + 1) : "";
            String filename = index >= 0 ? staticPath.substring(index + 1) : staticPath;

            // 拆分文件名与后缀
            int dotIndex = filename.lastIndexOf('.');
            if (dotIndex > 0) {
                name = filename.substring(0, dotIndex);
                suffix = filename.substring(dotIndex);  // 保留 . 后缀
            } else {
                name = filename;
                suffix = StrUtils.DOT + suffix;
            }

            if (isMultiple) {
                name = safeAlias(catalog) + name;
            }

            finalFileName = name + suffix;
            pagedFileName = name + "_" + TemplateContext.PlaceHolder_PageNo + suffix;
            directory = siteRoot + dir;

        } else {
            // 自动构建静态路径
            String path = ContentCoreUtils.getContentStaticPath(site, catalog, content);
            directory = siteRoot + path;

            name = content.getId().toString();
            if(isMultiple){
                name = safeAlias(catalog) + name;
            }
            finalFileName = name + StrUtils.DOT + suffix;
            pagedFileName = name + "_" + TemplateContext.PlaceHolder_PageNo + StrUtils.DOT + suffix;
        }

        context.setDirectory(directory);
        context.setFirstFileName(finalFileName);
        context.setOtherFileName(pagedFileName);

    }

    private String safeAlias(CmsColumnDO catalog) {
        return catalog != null && catalog.getAlias() != null ? catalog.getAlias() : "";
    }

    private void doContentExStaticize(CmsContentDO content, String publishPipeCode) {
        CmsSiteDO site = siteService.getSite(content.getSiteId());

        // 标题内容不需要静态化
        if (content.isLinkContent()) {
            String msg = StrUtils.messageFormat("[{0}]标题内容不需要静态化[{1}]：{2}",
                    publishPipeCode, site.getName(), content.getTitle());
            logger.warn(msg);
            addErrMessage(msg);
            return;
        }

        List<CmsQuestionAssignDO> list = questionAssignMapper.selectList(CmsQuestionAssignDO::getInfoId, content.getId());
        if (list.isEmpty()) {
            String msg = StrUtils.messageFormat("[{0}]标题内容无有效栏目[{1}]：{2}",
                    publishPipeCode, site.getName(), content.getTitle());
            logger.warn(msg);
            addErrMessage(msg);
            return;
        }

        Set<Long> categoryIds = list.stream().map(CmsQuestionAssignDO::getCategoryId).collect(Collectors.toSet());
        List<CmsColumnDO> catalogs = catalogService.getCatalogMap(categoryIds).values().stream().toList();
        boolean isMultiple = catalogs.size() > 1;

        for (CmsColumnDO catalog : catalogs){
            String exTemplate = ContentUtils.getContentExTemplate(content, catalog, publishPipeCode);
            if (StrUtils.isEmpty(exTemplate)) {
                continue; // 未设置扩展模板直接跳过
            }

            processStaticPage(site, catalog, content, exTemplate, publishPipeCode, ctx -> {
                String siteRoot = SiteUtils.getSiteRoot(site, publishPipeCode);
                String dir = ContentCoreUtils.getContentStaticPath(site, catalog, content);
                ctx.setDirectory(siteRoot + dir);

                String fileName = ContentUtils.getContextExFileName(content.getId(), site.getStaticSuffix(publishPipeCode));
                if (isMultiple) {
                    fileName = safeAlias(catalog) + fileName;
                }
                ctx.setFirstFileName(fileName);
            }, "内容扩展模板");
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


    private void processStaticPage(CmsSiteDO site, CmsColumnDO catalog, CmsContentDO content,
                                   String templatePath, String publishPipeCode,
                                   Consumer<TemplateContext> contextCustomizer, String type) {
        if (StrUtils.isEmpty(templatePath)) {
            return; // 模板路径为空直接跳过
        }

        File templateFile = templateService.findTemplateFile(site, templatePath, publishPipeCode);
        if (templateFile == null) {
            String msg = StrUtils.messageFormat("[{0}]{1}模板不存在[{2}#{3}]：{4}",
                    publishPipeCode, type, site.getName(), catalog.getName(), content.getTitle());
            logger.warn(msg);
            addErrMessage(msg);
            return;
        }

        try {
            long start = System.currentTimeMillis();
            String templateKey = SiteUtils.getTemplateKey(site.getPath(), publishPipeCode, templatePath);
            TemplateContext context = new TemplateContext(templateKey, false, publishPipeCode);

            // 初始化上下文
            TemplateUtils.initGlobalVariables(site, context);
            ITemplateType templateType = templateService.getTemplateType(ContentTemplateType.TypeId);
            templateType.initTemplateData(content.getId(), context, catalog.getId());

            // 自定义输出路径与文件名
            contextCustomizer.accept(context);

            // 执行静态化
            staticizeService.process(context);

            logger.debug("[{}]{}解析 [{}#{}]：{}，耗时：{}ms", publishPipeCode, type, site.getName(),
                    catalog.getName(), content.getTitle(), (System.currentTimeMillis() - start));
        } catch (TemplateException | IOException e) {
            String msg = StrUtils.messageFormat("[{0}]{1}解析失败：[{2}] {3}",
                    publishPipeCode, type, catalog.getName(), content.getTitle());
            logger.error(msg, e);
            addErrMessage(msg);
        }
    }
}
