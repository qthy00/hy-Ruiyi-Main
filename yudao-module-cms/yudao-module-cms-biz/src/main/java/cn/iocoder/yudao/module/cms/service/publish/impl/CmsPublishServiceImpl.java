package cn.iocoder.yudao.module.cms.service.publish.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.framework.common.util.io.FileExUtils;

import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.cms.controller.admin.staticize.vo.PublishContentQueryParam;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentAssignDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentAssignMapper;
import cn.iocoder.yudao.module.cms.listener.event.AfterContentPublishEvent;
import cn.iocoder.yudao.module.cms.service.template.CmsTemplateResolver;
import cn.iocoder.yudao.module.cms.utils.ContentCoreUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsPageWidgetDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.publishPipe.CmsPublishPipeDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.system.async.AsyncTask;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import cn.iocoder.yudao.module.cms.publish.IPublishStrategy;
import cn.iocoder.yudao.module.cms.publish.staticize.CatalogStaticizeType;
import cn.iocoder.yudao.module.cms.publish.staticize.ContentStaticizeType;
import cn.iocoder.yudao.module.cms.publish.staticize.SiteStaticizeType;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.column.impl.CatalogType_Link;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.content.IContent;
import cn.iocoder.yudao.module.cms.service.content.IContentType;
import cn.iocoder.yudao.module.cms.service.internal.IInternalDataType;
import cn.iocoder.yudao.module.cms.service.pageWidget.IPageWidget;
import cn.iocoder.yudao.module.cms.service.publish.CmsPublishService;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeProp;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
import cn.iocoder.yudao.module.cms.service.publishPipe.impl.PublishPipeProp_ContentTemplate;
import cn.iocoder.yudao.module.cms.service.publishPipe.impl.PublishPipeProp_DefaultListTemplate;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.service.template.CmsTemplateService;
import cn.iocoder.yudao.module.cms.template.ITemplateType;
import cn.iocoder.yudao.module.cms.template.impl.CatalogTemplateType;
import cn.iocoder.yudao.module.cms.template.impl.ContentTemplateType;
import cn.iocoder.yudao.module.cms.template.impl.SiteTemplateType;
import cn.iocoder.yudao.module.cms.utils.*;
import cn.iocoder.yudao.module.staticize.StaticizeService;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import freemarker.template.TemplateException;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.StringWriter;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;
import static cn.iocoder.yudao.module.cms.utils.TemplateUtils.*;
import static cn.iocoder.yudao.module.system.async.AsyncTaskManager.checkInterrupt;
import static cn.iocoder.yudao.module.system.async.AsyncTaskManager.setTaskProgressInfo;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/18 00:11
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class CmsPublishServiceImpl implements CmsPublishService, ApplicationContextAware {


    private final CmsSiteService siteService;

    private final CmsColumnService catalogService;

    private final CmsContentService contentService;

    private final CmsTemplateService templateService;

    private final CmsPublishPipeService publishPipeService;

    private final StaticizeService staticizeService;

    private final AsyncTaskManager asyncTaskManager;

    private final IPublishStrategy publishStrategy;

    private final CmsContentAssignMapper cmsContentAssignMapper;


    @Override
    public String getSitePageData(CmsSiteDO site, IInternalDataType.RequestData requestData)
            throws IOException, TemplateException {
        String indexTemplate = site.getIndexTemplate(requestData.getPublishPipeCode());
        File templateFile = templateService.findTemplateFile(site, indexTemplate, requestData.getPublishPipeCode());
        if (Objects.isNull(templateFile)) {
            return "模板文件不存在";
        }
        // 模板ID = 通道:站点目录:模板文件名
        String templateKey = SiteUtils.getTemplateKey(site.getPath(), requestData.getPublishPipeCode(), indexTemplate);
        TemplateContext context = new TemplateContext(templateKey, requestData.isPreview(), requestData.getPublishPipeCode());
        // init template data mode
        TemplateUtils.initGlobalVariables(site, context);
        Map<String, String> params = requestData.getParams();
        context.getVariables().put(TemplateUtils.TemplateVariable_Request, Objects.requireNonNullElse(params, Map.of()));
        if (context.isPreview()) {
            context.getVariables().put(TemplateVariable_Token, params.get(TemplateVariable_Token));
            context.getVariables().put(TemplateVariable_TokenName, params.get(TemplateVariable_TokenName));
        }
        // init templateType data to data mode
        ITemplateType templateType = templateService.getTemplateType(SiteTemplateType.TypeId);
        templateType.initTemplateData(site.getId(), context, null);

        long s = System.currentTimeMillis();
        try (StringWriter writer = new StringWriter()) {
            staticizeService.process(context, writer);
            return writer.toString();
        } finally {
            log.debug("[{}]首页模板解析：{}\t耗时：{}ms", requestData.getPublishPipeCode(), site.getName(), System.currentTimeMillis() - s);
        }
    }

    @Override
    public void publishSiteIndex(CmsSiteDO site) {
        // 发布所有通道页面
        List<CmsPublishPipeDO> publishPipes = publishPipeService.getPublishPipeList(site.getId());
        if (publishPipes.isEmpty()) {
            throw exception(PUBLISH_PIPE_NOT_AVAILABLE);
        }
        asyncPublishSite(site);
    }


    @Override
    public AsyncTask publishAll(CmsSiteDO site, final String contentStatus) {
        AsyncTask asyncTask = new AsyncTask() {

            @Override
            public void run0() throws InterruptedException {
                // 发布全站先清理所有模板缓存
                templateService.clearSiteAllTemplateStaticContentCache(site.getId(), site.getPath());

                List<CmsColumnDO> catalogList = catalogService.selectListBySiteId(site.getId());
                Set<Long> catalogIds = catalogList.stream().map(CmsColumnDO::getId).collect(Collectors.toSet());
                // 发布内容
                publishContentByQuery(PublishContentQueryParam.builder()
                        .catalogIds(catalogIds)
                        .status(contentStatus)
                        .build());
                // 发布栏目
                publishAllCatalogs(catalogList);
                // 发布站点
                setProgressInfo(99, "正在发布首页：" + site.getName());
                asyncPublishSite(site);
                setProgressInfo(100, "发布完成");
            }
        };
        asyncTask.setType("Publish");
        asyncTask.setTaskId("Publish-Site-" + site.getId());
        asyncTask.setInterruptible(true);
        asyncTaskManager.execute(asyncTask);
        return asyncTask;
    }

    private void asyncPublishSite(CmsSiteDO site) {
        publishStrategy.publish(SiteStaticizeType.TYPE, site.getId().toString());
    }

    @Override
    public String getCatalogPageData(CmsColumnDO catalog, IInternalDataType.RequestData requestData)
            throws IOException, TemplateException {
        if (CatalogType_Link.ID.equals(catalog.getCatalogType())) {
            return "链接类型栏目无独立页面：" + catalog.getName();
        }
        String publishPipeCode = requestData.getPublishPipeCode();
        CmsSiteDO site = this.siteService.getSite(catalog.getSiteId());
        CmsTemplateResolver resolver = new CmsTemplateResolver(site, catalog, publishPipeCode, publishPipeService);
        String type = requestData.getParams().getOrDefault(TemplateVariable_ContentType, "");
        String tag = requestData.getParams().getOrDefault(TemplateVariable_Tag, "");
        String template = "";

        boolean listFlag = true;
        List<String> contentTypes = catalogService.getAllowedContentTypes(catalog.getId(), catalog.getSiteId());
        if("index".equals(type)){
            template = resolver.getIndexTemplate();
            listFlag = false;
        }else if("list".equals(type)){
            template = resolver.getFallbackListTemplate();
        }else if(contentTypes.contains(type)){
            template = resolver.getTypeListTemplate(type);
        }
        if(StringUtils.isBlank(template)){
            return "未指定预览的栏目类型（首页/列表）";
        }

        File templateFile = templateService.findTemplateFile(site, template, publishPipeCode);
        if (Objects.isNull(templateFile) || !templateFile.exists()) {
            return "模板文件不存在";
        }
        long s = System.currentTimeMillis();
        // 生成静态页面
        String templateKey = SiteUtils.getTemplateKey(site.getPath(), publishPipeCode, template);
        TemplateContext ctx = new TemplateContext(templateKey, requestData.isPreview(), publishPipeCode);
        ctx.setPageIndex(requestData.getPageIndex());
        // init template variables
        TemplateUtils.initGlobalVariables(site, ctx);
        Map<String, String> params = requestData.getParams();
        if (ctx.isPreview()) {
            ctx.getVariables().put(TemplateVariable_Token, params.get(TemplateVariable_Token));
            ctx.getVariables().put(TemplateVariable_TokenName, params.get(TemplateVariable_TokenName));
        }
        ctx.getVariables().put(TemplateUtils.TemplateVariable_Request, Objects.requireNonNullElse(params, Map.of()));
        ctx.getVariables().put(TemplateVariable_Tag, tag);
        ctx.getVariables().put(TemplateVariable_ContentType, type);
        // init templateType variables
        ITemplateType templateType = templateService.getTemplateType(CatalogTemplateType.TypeId);
        templateType.initTemplateData(catalog.getId(), ctx, null);
        // 分页链接
        if (listFlag) {
            String catalogLink = CatalogUtils.getCatalogListLink(site, catalog, 1, publishPipeCode,type, tag, requestData.isPreview());
            ctx.setFirstFileName(catalogLink);
            ctx.setOtherFileName(catalogLink + "&pi=" + TemplateContext.PlaceHolder_PageNo);
        }
        try (StringWriter writer = new StringWriter()) {
            staticizeService.process(ctx, writer);
            return writer.toString();
        } finally {
            log.debug("[{}]栏目页模板解析：{}，耗时：{}ms", publishPipeCode, catalog.getName(),
                    (System.currentTimeMillis() - s));
        }
    }

    //@Override
    //public String getCatalogPageData(CmsColumnDO catalog,
    //                                 IInternalDataType.RequestData requestData,
    //                                 boolean listFlag
    //) throws IOException, TemplateException {
    //    if (CatalogType_Link.ID.equals(catalog.getCatalogType())) {
    //        return "链接类型栏目无独立页面：" + catalog.getName();
    //    }
    //    String templateFilename = catalog.getListTemplate(requestData.getPublishPipeCode());
    //    if (!listFlag && requestData.getPageIndex() == 1) {
    //        // 获取首页模板
    //        String indexTemplate = catalog.getIndexTemplate(requestData.getPublishPipeCode());
    //        if (StringUtils.isNotEmpty(indexTemplate)) {
    //            templateFilename = indexTemplate;
    //        } else {
    //            listFlag = true;
    //        }
    //    }
    //    CmsSiteDO site = siteService.getSite(catalog.getSiteId());
    //    if (StringUtils.isEmpty(templateFilename)) {
    //        // 站点默认模板
    //        templateFilename = PublishPipeProp_DefaultListTemplate.getValue(requestData.getPublishPipeCode(),
    //                site.getPublishPipeProps());
    //    }
    //    final String template = templateFilename;
    //    File templateFile = templateService.findTemplateFile(site, template, requestData.getPublishPipeCode());
    //    if (Objects.isNull(templateFile) || !templateFile.exists()) {
    //        return "模板文件不存在";
    //    }
    //    long s = System.currentTimeMillis();
    //    // 生成静态页面
    //    String templateKey = SiteUtils.getTemplateKey(site.getPath(), requestData.getPublishPipeCode(), template);
    //    TemplateContext templateContext = new TemplateContext(templateKey, requestData.isPreview(), requestData.getPublishPipeCode());
    //    templateContext.setPageIndex(requestData.getPageIndex());
    //    // init template variables
    //    TemplateUtils.initGlobalVariables(site, templateContext);
    //    Map<String, String> params = requestData.getParams();
    //    if (templateContext.isPreview()) {
    //        templateContext.getVariables().put(TemplateVariable_Token, params.get(TemplateVariable_Token));
    //        templateContext.getVariables().put(TemplateVariable_TokenName, params.get(TemplateVariable_TokenName));
    //    }
    //    templateContext.getVariables().put(TemplateUtils.TemplateVariable_Request, Objects.requireNonNullElse(params, Map.of()));
    //    // init templateType variables
    //    ITemplateType templateType = templateService.getTemplateType(CatalogTemplateType.TypeId);
    //    templateType.initTemplateData(catalog.getId(), templateContext, null);
    //    // 分页链接
    //    if (listFlag) {
    //        String catalogLink = catalogService.getCatalogListLink(catalog, 1, requestData.getPublishPipeCode(), requestData.isPreview());
    //        templateContext.setFirstFileName(catalogLink);
    //        templateContext.setOtherFileName(catalogLink + "&pi=" + TemplateContext.PlaceHolder_PageNo);
    //    }
    //    try (StringWriter writer = new StringWriter()) {
    //        staticizeService.process(templateContext, writer);
    //        return writer.toString();
    //    } finally {
    //        log.debug("[{}]栏目页模板解析：{}，耗时：{}ms", requestData.getPublishPipeCode(), catalog.getName(),
    //                (System.currentTimeMillis() - s));
    //    }
    //}

    @Override
    public AsyncTask publishCatalog(Set<Long> catalogIds, boolean publishChild, boolean publishDetail,
                                    final String publishStatus) {
        Map<Long, CmsColumnDO> catalogMap = catalogService.getCatalogMap(catalogIds);
        if (MapUtil.isEmpty(catalogMap)) {
            throw exception(COLUMN_MANAGER_NOT_EXISTS);
        }
        List<CmsColumnDO> catalogList = new ArrayList<>(catalogMap.values());
        CmsColumnDO first = catalogList.getFirst();
        Long siteId = first.getSiteId();
        List<CmsPublishPipeDO> publishPipes = publishPipeService.getPublishPipeList(siteId);
        if (publishPipes.isEmpty()) {
            throw exception(PUBLISH_PIPE_NOT_AVAILABLE);
        }

        AsyncTask asyncTask = new AsyncTask() {

            @Override
            public void run0() throws InterruptedException {
                setProgressInfo(5, "开始收集栏目");

                Set<CmsColumnDO> allCatalogs = collectAllCatalogs(catalogList, publishChild);
                List<CmsColumnDO> allCatalogList = new ArrayList<>(allCatalogs);
                Set<Long> allCatalogIds = allCatalogs.stream().map(CmsColumnDO::getId).collect(Collectors.toSet());

                int totalSteps = publishDetail ? 3 : 2;
                int step = 1;

                // 先发布内容
                if (publishDetail) {
                    setProgressInfo(getPercentage(step++, totalSteps), "开始发布内容");
                    publishContentByQuery(PublishContentQueryParam.builder()
                            .catalogIds(allCatalogIds)
                            .status(publishStatus)
                            .build());
                }
                // 再发布栏目
                setProgressInfo(getPercentage(step++, totalSteps), "开始发布栏目");
                publishAllCatalogs(allCatalogList);
                // 发布站点
                setProgressInfo(getPercentage(step, totalSteps), "开始发布站点");
                asyncPublishSite(siteService.getSite(siteId));

                setProgressInfo(100, "发布完成");
            }
        };

        asyncTask.setType("Publish");
        asyncTask.setTaskId("Publish-Catalog-" + first.getId());
        asyncTask.setInterruptible(true);
        asyncTaskManager.execute(asyncTask);
        return asyncTask;
    }

    private int getPercentage(int step, int totalSteps) {
        return (int) Math.round(100.0 * step / totalSteps);
    }

    private Set<CmsColumnDO> collectAllCatalogs(List<CmsColumnDO> baseCatalogs, boolean includeChildren) {
        Set<CmsColumnDO> result = new HashSet<>(baseCatalogs);
        if (!includeChildren) return result;

        for (CmsColumnDO catalog : baseCatalogs) {
            List<CmsColumnDO> children = catalogService.selectListByQuery(
                    new LambdaQueryWrapper<CmsColumnDO>()
                            .eq(CmsColumnDO::getStaticFlag, YesOrNo.YES)
                            .eq(CmsColumnDO::getVisibleFlag, YesOrNo.YES)
                            .likeRight(CmsColumnDO::getParentList, catalog.getParentList())
            );
            result.addAll(children);
        }
        return result;
    }

    private void publishAllCatalogs(List<CmsColumnDO> catalogs) throws InterruptedException {

        List<CmsColumnDO> filteredList = catalogs.stream()
                .filter(c -> !CatalogType_Link.ID.equals(c.getCatalogType())) // 链接栏目直接跳过
                .toList();

        for (int i = 0; i < filteredList.size(); i++) {
            CmsColumnDO catalog = catalogs.get(i);
            setTaskProgressInfo((i * 100) / catalogs.size(), "正在发布栏目：" + catalog.getName());
            publishStrategy.publish(CatalogStaticizeType.TYPE, catalog.getId().toString());
            checkInterrupt();
        }
    }


    private String getDetailTemplate(CmsSiteDO site, CmsColumnDO catalog, CmsContentDO content, String publishPipeCode) {
        String detailTemplate = PublishPipeProp_ContentTemplate.getValue(publishPipeCode,
                content.getPublishPipeProps());
        if (StringUtils.isEmpty(detailTemplate)) {
            // 无内容独立模板取栏目配置
            detailTemplate = publishPipeService.getPublishPipePropValue(
                    CmsPublishPipeProp.DetailTemplatePropPrefix + content.getContentType(), publishPipeCode,
                    catalog.getPublishPipeProps());
            if (StringUtils.isEmpty(detailTemplate)) {
                // 无栏目配置去站点默认模板配置
                detailTemplate = publishPipeService.getPublishPipePropValue(
                        CmsPublishPipeProp.DefaultDetailTemplatePropPrefix + content.getContentType(), publishPipeCode,
                        site.getPublishPipeProps());
            }
        }
        return detailTemplate;
    }

    @Override
    public String getContentPageData(CmsContentDO content, IInternalDataType.RequestData requestData)
            throws IOException, TemplateException {
        CmsSiteDO site = siteService.getSite(content.getSiteId());
        List<Long> catalogIds = cmsContentAssignMapper.getCategoryIdsByContentId(content.getId());
        if(CollUtil.isEmpty(catalogIds)){
            return "该信息尚未分配栏目";
        }
        Long catalogId = catalogIds.getFirst();
        CmsColumnDO catalog = catalogService.getCatalog(catalogId);
        if (content.isLinkContent()) {
            throw new RuntimeException("标题内容：" + content.getTitle() + "，跳转链接：" + content.getRedirectUrl());
        }
        // 查找模板
        final String detailTemplate = getDetailTemplate(site, catalog, content, requestData.getPublishPipeCode());
        File templateFile = templateService.findTemplateFile(site, detailTemplate, requestData.getPublishPipeCode());

        if (Objects.isNull(templateFile) || !templateFile.exists()) {
            return "模板文件不存在";
        }
        long s = System.currentTimeMillis();
        // 生成静态页面
        try (StringWriter writer = new StringWriter()) {
            IContentType contentType = ContentCoreUtils.getContentType(content.getContentType());
            // 模板ID = 通道:站点目录:模板文件名
            String templateKey = SiteUtils.getTemplateKey(site.getPath(), requestData.getPublishPipeCode(), detailTemplate);
            TemplateContext templateContext = new TemplateContext(templateKey, requestData.isPreview(), requestData.getPublishPipeCode());
            templateContext.setPageIndex(requestData.getPageIndex());
            // init template data mode
            TemplateUtils.initGlobalVariables(site, templateContext);
            Map<String, String> params = requestData.getParams();
            if (templateContext.isPreview()) {
                templateContext.getVariables().put(TemplateVariable_Token, params.get(TemplateVariable_Token));
                templateContext.getVariables().put(TemplateVariable_TokenName, params.get(TemplateVariable_TokenName));
            }
            templateContext.getVariables().put(TemplateUtils.TemplateVariable_Request, Objects.requireNonNullElse(params, Map.of()));
            // init templateType data to data mode
            ITemplateType templateType = templateService.getTemplateType(ContentTemplateType.TypeId);
            templateType.initTemplateData(content.getId(), templateContext, catalogId);
            // 分页链接
            String contentLink = contentService.getContentLink(content, 1, requestData.getPublishPipeCode(), requestData.isPreview(), catalogId);
            templateContext.setFirstFileName(contentLink);
            templateContext.setOtherFileName(contentLink + "&pi=" + TemplateContext.PlaceHolder_PageNo);
            // staticize
            staticizeService.process(templateContext, writer);
            log.debug("[{}][{}]内容模板解析：{}，耗时：{}", requestData.getPublishPipeCode(), contentType.getId(), content.getTitle(),
                    System.currentTimeMillis() - s);
            return writer.toString();
        }
    }

    /**
     * 内容发布
     */
    @Override
    public AsyncTask publishContent(Long siteId, List<Long> contentIds, List<String> types, String status) {

        Long tenantId = TenantContextHolder.getTenantId();
        AsyncTask asyncTask = new AsyncTask() {

            @Override
            public void run0() {
                TenantContextHolder.setTenantId(tenantId);
                try {
                    if (CollUtil.isEmpty(contentIds)) {
                        publishContentByQuery(PublishContentQueryParam.builder()
                                .contentTypes(types)
                                .siteId(siteId)
                                .status(status)
                                .build());
                    } else {
                        publishContentByIds(contentIds);
                    }
                    setProgressInfo(100, "发布完成");
                } catch (Exception e) {
                    log.error("内容发布失败", e);
                    setProgressInfo(100, "发布失败：" + e.getMessage());
                }
            }
        };

        asyncTask.setType("Publish");
        asyncTask.setTaskId("Publish-Content");
        asyncTask.setInterruptible(true);
        asyncTaskManager.execute(asyncTask);
        return asyncTask;

    }

    private void publishContentByQuery(PublishContentQueryParam param) throws InterruptedException {
        MPJLambdaWrapper<CmsContentDO> query = new MPJLambdaWrapper<CmsContentDO>()
                .leftJoin(CmsContentAssignDO.class, CmsContentAssignDO::getInfoId, CmsContentDO::getId)
                .eqIfExists(CmsContentDO::getSiteId, param.getSiteId())
                .in(CollUtil.isNotEmpty(param.getContentTypes()), CmsContentDO::getContentType, param.getContentTypes())
                .in(CollUtil.isNotEmpty(param.getCatalogIds()), CmsContentAssignDO::getCategoryId, param.getCatalogIds())
                .eqIfExists(CmsContentDO::getStatus, param.getStatus())
                .ne(CmsContentDO::getLinkFlag, YesOrNo.YES); // 默认排除链接内容

        long total = contentService.getContentCountByQuery(query);
        if (total > 0) {
            publishContentByPagedQuery(query, total);
        }
    }

    private void publishContentByIds(List<Long> contentIds) throws InterruptedException {
        List<CmsContentDO> list = contentService.dao().listByIds(contentIds);
        if (CollUtil.isEmpty(list)) return;


        Set<Long> catalogIds = new HashSet<>();
        int count = 1;
        int total = list.size();
        for (CmsContentDO cmsContent : list) {
            IContentType contentType = ContentCoreUtils.getContentType(cmsContent.getContentType());
            IContent<?> content = contentType.loadContent(cmsContent);

            String INFO_STRING = "正在发布内容：[%s/%s]";
            setTaskProgressInfo((count * 100 / total), String.format(INFO_STRING, count, total));

            catalogIds.addAll(content.getCatalogIds());
            if (content.publish()) {
                Long tenantId = TenantContextHolder.getTenantId();
                SpringUtil.publishEvent(new AfterContentPublishEvent(contentType, content, tenantId));
            }
            checkInterrupt();
            count++;
        }

        // 发布栏目及其父级栏目
        Map<Long, CmsColumnDO> catalogMap = catalogService.getCatalogMap(catalogIds);
        for (CmsColumnDO catalog : catalogMap.values()) {
            if (catalog == null) continue;

            long parentId = catalog.getParentId();
            while (parentId > 0) {
                CmsColumnDO parent = catalogService.getCatalog(parentId);
                if (parent == null) break;
                catalogMap.put(parent.getId(), parent);
                parentId = parent.getParentId();
            }
        }

        // 发布栏目
        int finalTotal = catalogMap.size() + list.size() + 1;
        publishAllCatalogs(new ArrayList<>(catalogMap.values()));
         //发布站点首页
        setTaskProgressInfo((finalTotal - 1) * 100 / finalTotal, "正在发布站点首页");
        CmsSiteDO site = siteService.getSite(list.getFirst().getSiteId());
        asyncPublishSite(site);
    }

    /**
     * 通用分页发布内容方法
     */
    private void publishContentByPagedQuery(MPJLambdaWrapper<CmsContentDO> baseQuery, long total) throws InterruptedException {

        final int pageSize = 500;
        long lastContentId = 0L;
        int count = 1;

        while (true) {

            baseQuery.gt(CmsContentDO::getId, lastContentId).orderByAsc(CmsContentDO::getId);

            PageParam pageParam = new PageParam().setPageNo(1).setPageSize(pageSize);
            PageResult<CmsContentDO> page = contentService.getContentPageByQuery(pageParam, baseQuery);

            for (CmsContentDO contentDO : page.getList()) {
                String INFO_STRING = "正在发布内容：[%s/%s]";
                setTaskProgressInfo((int) (count * 100 / total), String.format(INFO_STRING, count, total));
                lastContentId = contentDO.getId();

                IContentType contentType = ContentCoreUtils.getContentType(contentDO.getContentType());
                IContent<?> content = contentType.newContent();
                content.setContentEntity(contentDO);
                content.publish();

                checkInterrupt();
                count++;
            }

            if (page.getList().size() < pageSize) break;
        }
    }

    @Override
    public void asyncPublishContent(IContent<?> content) {
        List<CmsColumnDO> catalogs = content.getCatalogs();
        // 栏目如果没有开启静态化，则不发布
        for (CmsColumnDO catalog : catalogs) {
            if (!catalog.isStaticize()) {
                return;
            }
        }
        // 如果没有发布通道，则不发布
        List<CmsPublishPipeDO> publishPipeCodes = publishPipeService.getPublishPipeList(content.getSiteId());
        if (publishPipeCodes.isEmpty()) {
            return;
        }
        publishStrategy.publish(ContentStaticizeType.TYPE, content.getContentEntity().getId().toString());
        // 关联内容静态化，映射的引用内容
        LambdaQueryWrapper<CmsContentDO> q = new LambdaQueryWrapper<CmsContentDO>()
                .eq(CmsContentDO::getCopyId, content.getContentEntity().getId())
                .eq(CmsContentDO::getCopyType, ContentCopyType.Mapping);
        List<CmsContentDO> mappingContents = contentService.dao().list(q);
        for (CmsContentDO mappingContent : mappingContents) {
            publishStrategy.publish(ContentStaticizeType.TYPE, mappingContent.getId().toString());
        }
    }

    @Override
    public String getContentExPageData(CmsContentDO content, String publishPipeCode, boolean isPreview)
            throws IOException, TemplateException {
        CmsSiteDO site = siteService.getSite(content.getSiteId());

        List<Long> catalogIds = cmsContentAssignMapper.getCategoryIdsByContentId(content.getId());
        if(CollUtil.isEmpty(catalogIds)){
            return "该信息尚未分配栏目";
        }
        Long catalogId = catalogIds.getFirst();

        CmsColumnDO catalog = catalogService.getCatalog(catalogId);
        if (!catalog.isStaticize()) {
            throw new RuntimeException("栏目设置不静态化：" + content.getTitle());
        }
        if (content.isLinkContent()) {
            throw new RuntimeException("标题内容：" + content.getTitle() + "，跳转链接：" + content.getRedirectUrl());
        }
        String exTemplate = ContentUtils.getContentExTemplate(content, catalog, publishPipeCode);
        // 查找模板
        File templateFile = templateService.findTemplateFile(site, exTemplate, publishPipeCode);
        if (Objects.isNull(templateFile) || !templateFile.exists()) {
            throw exception(TEMPLATE_EMPTY, exTemplate);
        }

        long s = System.currentTimeMillis();
        // 生成静态页面
        try (StringWriter writer = new StringWriter()) {
            IContentType contentType = ContentCoreUtils.getContentType(content.getContentType());
            // 模板ID = 通道:站点目录:模板文件名
            String templateKey = SiteUtils.getTemplateKey(site.getPath(), publishPipeCode, exTemplate);
            TemplateContext templateContext = new TemplateContext(templateKey, isPreview, publishPipeCode);
            // init template data mode
            TemplateUtils.initGlobalVariables(site, templateContext);
            // init templateType data to data mode
            ITemplateType templateType = templateService.getTemplateType(ContentTemplateType.TypeId);
            templateType.initTemplateData(content.getId(), templateContext, catalogId);
            // staticize
            staticizeService.process(templateContext, writer);
            log.debug("[{}][{}]内容扩展模板解析：{}，耗时：{}", publishPipeCode, contentType.getId(), content.getTitle(),
                    System.currentTimeMillis() - s);
            return writer.toString();
        }
    }

    @Override
    public String getPageWidgetPageData(CmsPageWidgetDO pageWidget, boolean isPreview)
            throws IOException, TemplateException {
        CmsSiteDO site = siteService.getSite(pageWidget.getSiteId());
        File templateFile = templateService.findTemplateFile(site, pageWidget.getTemplate(),
                pageWidget.getPublishPipeCode());
        if (Objects.isNull(templateFile) || !templateFile.exists()) {
            return "模板文件不存在";
        }

        // 生成静态页面
        try (StringWriter writer = new StringWriter()) {
            long s = System.currentTimeMillis();
            // 模板ID = 通道:站点目录:模板文件名
            String templateKey = SiteUtils.getTemplateKey(site.getPath(), pageWidget.getPublishPipeCode(),
                    pageWidget.getTemplate());
            TemplateContext templateContext = new TemplateContext(templateKey, isPreview,
                    pageWidget.getPublishPipeCode());
            // init template global variables
            TemplateUtils.initGlobalVariables(site, templateContext);
            templateContext.getVariables().put(TemplateUtils.TemplateVariable_PageWidget, pageWidget);
            // init templateType data to data mode
            ITemplateType templateType = templateService.getTemplateType(SiteTemplateType.TypeId);
            templateType.initTemplateData(site.getId(), templateContext, null);
            // staticize
            staticizeService.process(templateContext, writer);
            log.debug("[{}]页面部件【{}#{}】模板解析耗时：{}ms", pageWidget.getPublishPipeCode(), pageWidget.getName(),
                    pageWidget.getCode(), System.currentTimeMillis() - s);
            return writer.toString();
        }
    }


    @Override
    public void pageWidgetStaticize(IPageWidget pageWidget) {
        long s = System.currentTimeMillis();
        CmsPageWidgetDO pw = pageWidget.getPageWidgetEntity();
        CmsSiteDO site = siteService.getSite(pw.getSiteId());
        File templateFile = templateService.findTemplateFile(site, pw.getTemplate(), pw.getPublishPipeCode());
        if (Objects.isNull(templateFile)) {
            log.warn("页面部件【{}#{}】模板未配置或文件不存在", pw.getName(), pw.getCode());
            return;
        }
        try {
            // 静态化目录
            String dirPath = SiteUtils.getSiteRoot(site, pw.getPublishPipeCode()) + pw.getPath();
            FileExUtils.mkdirs(dirPath);
            // 自定义模板上下文
            String templateKey = SiteUtils.getTemplateKey(site.getPath(), pw.getPublishPipeCode(), pw.getTemplate());
            TemplateContext templateContext = new TemplateContext(templateKey, false, pw.getPublishPipeCode());
            templateContext.setDirectory(dirPath);
            String staticFileName = PageWidgetUtils.getStaticFileName(pw, site.getStaticSuffix(pw.getPublishPipeCode()));
            templateContext.setFirstFileName(staticFileName);
            // init template data mode
            TemplateUtils.initGlobalVariables(site, templateContext);
            templateContext.getVariables().put(TemplateUtils.TemplateVariable_PageWidget, pw);
            // init templateType data to data mode
            ITemplateType templateType = templateService.getTemplateType(SiteTemplateType.TypeId);
            templateType.initTemplateData(site.getId(), templateContext, null);
            // staticize
            staticizeService.process(templateContext);
            log.debug("[{}]页面部件模板解析：{}，耗时：{}ms", pw.getPublishPipeCode(), pw.getCode(), System.currentTimeMillis() - s);
        } catch (TemplateException | IOException e) {
            log.error(AsyncTaskManager.addErrMessage(StrUtils.messageFormat("[{0}]页面部件模板解析失败：{1}#{2}",
                    pw.getPublishPipeCode(), pw.getName(), pw.getCode())), e);
        }
    }


    @Override
    public void setApplicationContext(@NotNull ApplicationContext applicationContext) throws BeansException {
        applicationContext = applicationContext;
    }


    private void catchException(HttpServletResponse response) {
        try {
            response.getWriter();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
