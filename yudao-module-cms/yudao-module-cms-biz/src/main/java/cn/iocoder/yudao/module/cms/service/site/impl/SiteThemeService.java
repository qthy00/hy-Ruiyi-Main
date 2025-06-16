package cn.iocoder.yudao.module.cms.service.site.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.config.CmsConfig;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsPageWidgetDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsQuestionAssignDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.contentRela.CmsContentRelaDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.publishPipe.CmsPublishPipeDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.resource.CmsResourceDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.siteProperty.CmsSitePropertyDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsQuestionAssignMapper;
import cn.iocoder.yudao.module.cms.service.advertisement.CmsPageWidgetService;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.column.impl.CatalogType_Link;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.content.IContentType;
import cn.iocoder.yudao.module.cms.service.contentRela.CmsContentRelaService;
import cn.iocoder.yudao.module.cms.service.core.ICoreDataHandler;
import cn.iocoder.yudao.module.cms.service.internal.InternalURL;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceService;
import cn.iocoder.yudao.module.cms.service.resource.IResourceType;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.service.siteProperty.CmsSitePropertyService;
import cn.iocoder.yudao.module.cms.utils.CatalogUtils;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import cn.iocoder.yudao.module.cms.utils.SiteUtils;
import cn.iocoder.yudao.module.system.async.AsyncTask;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jodd.io.ZipUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author Lilia
 * @Description 站点导入导出
 * @date 2025/3/14 00:55
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class SiteThemeService {

    private final AsyncTaskManager asyncTaskManager;

    private final CmsPublishPipeService publishPipeService;

    private final CmsSiteService siteService;

    private final CmsSitePropertyService sitePropertyService;

    private final CmsColumnService catalogService;

    private final CmsQuestionAssignMapper questionAssignMapper;

    private final CmsPageWidgetService pageWidgetService;

    private final CmsResourceService resourceService;

    private final CmsContentService contentService;

    private final CmsContentRelaService contentRelaService;

    private final List<ICoreDataHandler> contentCoreHandlers;

    private final Map<String, IContentType> contentTypes;

    public AsyncTask importSiteTheme(CmsSiteDO site, final File zipFile, Long operator) {
        // TODO 校验数据，必须无栏目、内容、页面部件等数据的站点才能导入
        AsyncTask asyncTask = new AsyncTask() {

            @Override
            public void run0() throws Exception {
                SiteImportContext context = new SiteImportContext(site);
                context.setOperator(operator.toString());
                // 解压导入zip包
                AsyncTaskManager.setTaskTenPercentProgressInfo("正在解压");
                String destDir = SiteUtils.getSiteResourceRoot(site) + SiteImportContext.ImportDir;
                ZipUtil.unzip(zipFile, new File(destDir));
                try {
                    List<File> files = context.readDataFiles(CmsSiteDO.TABLE_NAME);
                    CmsSiteDO sourceSite = JsonUtils.parseObject(files.get(0), CmsSiteDO.class);
                    context.setSourceSite(sourceSite);
                    // 导入站点扩展属性
                    AsyncTaskManager.setTaskTenPercentProgressInfo("正在导入站点扩展属性数据");
                    files = context.readDataFiles(CmsSitePropertyDO.TABLE_NAME);
                    files.forEach(file -> {
                        List<CmsSitePropertyDO> list = JsonUtils.parseArray(file, CmsSitePropertyDO.class);
                        list.forEach(data -> {
                            Long propertyId = data.getId();
                            try {
                                data.setId(IdUtils.getSnowflakeId());
                                data.setSiteId(site.getId());
                                data.setCreator(context.getOperator());
                                sitePropertyService.createSiteProperty(data);
                            } catch (Exception e) {
                                this.addErrorMessage("导入站点扩展属性数据`" + propertyId + "`失败：" + e.getMessage());
                                log.error("Import site property failed: {}", propertyId, e);
                            }
                        });
                    });
                    // 导入素材数据
                    AsyncTaskManager.setTaskTenPercentProgressInfo("正在导入资源数据");
                    files = context.readDataFiles(CmsResourceDO.TABLE_NAME);
                    files.forEach(file -> {
                        List<CmsResourceDO> list = JsonUtils.parseArray(file, CmsResourceDO.class);
                        list.forEach(data -> {
                            Long oldResource = data.getId();
                            try {
                                data.setId(IdUtils.getSnowflakeId());
                                data.setSiteId(site.getId());
                                data.setCreator(context.getOperator());
                                resourceService.createResource(data);
                                context.getResourceIdMap().put(oldResource, data.getId());
                            } catch (Exception e) {
                                this.addErrorMessage("导入素材资源数据`" + oldResource + "`失败：" + e.getMessage());
                                log.error("Import site resource failed: {}", oldResource, e);
                            }
                        });
                    });
                    // 处理站点数据
                    if (sourceSite != null) {
                        site.setConfigProps(sourceSite.getConfigProps());
                        site.setPublishPipeProps(sourceSite.getPublishPipeProps());
                        site.setResourceUrl(sourceSite.getResourceUrl());
                        site.setDescription(sourceSite.getDescription());
                        site.setSeoTitle(sourceSite.getSeoTitle());
                        site.setSeoKeywords(sourceSite.getSeoKeywords());
                        site.setSeoDescription(sourceSite.getSeoDescription());
                        site.setLogo(context.dealInternalUrl(sourceSite.getLogo()));
                    }
                   
                    siteService.updateById(site);
                    siteService.clearCache(site.getId());
                    // 导入栏目数据
                    List<CmsColumnDO> linkCatalogs = new ArrayList<>();
                    files = context.readDataFiles(CmsColumnDO.TABLE_NAME);
                    files.forEach(file -> {
                        List<CmsColumnDO> list = JsonUtils.parseArray(file, CmsColumnDO.class);
                        // 必须保证顺序
                        list.sort(Comparator.comparing(CmsColumnDO::getParentList));
                        list.forEach(data -> {
                            Long sourceCatalogId = data.getId();
                            try {
                                data.setId(IdUtils.getSnowflakeId());
                                data.setSiteId(site.getId());
                                data.setParentList(data.getId().toString());
                                if (IdUtils.validate(data.getParentId())) {
                                    Long pCatalogId = context.getCatalogIdMap().get(data.getParentId());
                                    CmsColumnDO parent = catalogService.getCatalog(pCatalogId);
                                    if (Objects.nonNull(parent)) {
                                        data.setParentId(parent.getId());
                                        data.setParentList(CatalogUtils.getCatalogAncestors(parent, data.getId()));
                                    } else {
                                        data.setParentId(0L);
                                    }
                                }
                                if (data.getTagIgnore() == null) {
                                    data.setTagIgnore(YesOrNo.NO); // 兼容历史主题包
                                }
                                data.setCreator(context.getOperator());
                                // 处理logo
                                data.setLogo(context.dealInternalUrl(data.getLogo()));
                                catalogService.createCatalog(data);
                                context.getCatalogIdMap().put(sourceCatalogId, data.getId());
                                if (CatalogType_Link.ID.equals(data.getCatalogType())) {
                                    linkCatalogs.add(data);
                                }
                            } catch (Exception e) {
                                this.addErrorMessage("导入栏目`"+sourceCatalogId+"`数据失败：" + data.getName());
                                log.error("Import catalog failed: {}", sourceCatalogId, e);
                            }
                        });
                    });
                    AsyncTaskManager.setTaskTenPercentProgressInfo("正在导入发布通道数据");
                    files = context.readDataFiles(CmsPublishPipeDO.TABLE_NAME);
                    files.forEach(file -> {
                        List<CmsPublishPipeDO> list = JsonUtils.parseArray(file, CmsPublishPipeDO.class);
                        for (CmsPublishPipeDO data : list) {
                            Long oldPublishPipeId = data.getId();
                            try {
                                data.setId(IdUtils.getSnowflakeId());
                                data.setSiteId(site.getId());
                                data.setCreator(operator.toString());
                                publishPipeService.createPublishPipe(data);
                            } catch (Exception e) {
                                this.addErrorMessage("导入发布通道数据`"+data.getCode()+"`失败：" + e.getMessage());
                                log.error("Import publish pipe failed: {}", oldPublishPipeId, e);
                            }
                        }
                    });
                    AsyncTaskManager.setTaskTenPercentProgressInfo("正在导入页面部件数据");
                    files = context.readDataFiles(CmsPageWidgetDO.TABLE_NAME);
                    files.forEach(file -> {
                        List<CmsPageWidgetDO> list = JsonUtils.parseArray(file, CmsPageWidgetDO.class);
                        list.forEach(data -> {
                            Long oldPageWidgetId = data.getId();
                            try {
                                data.setId(IdUtils.getSnowflakeId());
                                data.setSiteId(site.getId());
                                if (IdUtils.validate(data.getCatalogId())) {
                                    Long catalogId = context.getCatalogIdMap().get(data.getCatalogId());
                                    CmsColumnDO catalog = catalogService.getCatalog(catalogId);
                                    if (Objects.nonNull(catalog)) {
                                        data.setCatalogId(catalog.getId());
                                        data.setCatalogAncestors(catalog.getParentList());
                                    } else {
                                        this.addErrorMessage("页面部件栏目关联失败：" + data.getName());
                                    }
                                }
                                data.setCreator(context.getOperator());
                                pageWidgetService.savePageWidget(data);
                                context.getPageWidgetIdMap().put(oldPageWidgetId, data.getId());
                            } catch (Exception e) {
                                this.addErrorMessage("导入页面部件数据`" + oldPageWidgetId + "`失败：" + e.getMessage());
                                log.error("Import page widget failed: {}", oldPageWidgetId, e);
                            }
                        });
                    });
                    // 导入内容数据
                    List<CmsContentDO> linkContents = new ArrayList<>();
                    AsyncTaskManager.setTaskTenPercentProgressInfo("正在导入内容数据");
                    files = context.readDataFiles(CmsContentDO.TABLE_NAME);
                    files.forEach(file -> {
                        List<CmsContentDO> list = JsonUtils.parseArray(file, CmsContentDO.class);
                        list.forEach(content -> {
                            Long sourceContentId = content.getId();
                            try {
                                if (!contentTypes.containsKey(IContentType.BEAN_NAME_PREFIX + content.getContentType())) {
                                    throw new RuntimeException("Unsupported content type: " + content.getContentType());
                                }

                                List<CmsClassificationsReqVO> classifications = content.getClassifications();
                                if (CollUtil.isEmpty(classifications)) {
                                    throw new RuntimeException("Catalog is missing.");
                                }

                                content.setId(IdUtils.getSnowflakeId());
                                content.setSiteId(site.getId());
                                content.setDeptId(0L);
                                content.setDeptCode(StringUtils.EMPTY);
                                content.setCreator(operator.toString());
                                // 处理logo
                                if (StringUtils.isNotEmpty(content.getLogo()) && StrUtils.isEmpty(content.getImages())) {
                                    content.setImages(List.of(content.getLogo())); // 兼容老版本
                                }
                                if (StrUtils.isNotEmpty(content.getImages())) {
                                    content.setImages(content.getImages().stream().map(context::dealInternalUrl).toList());
                                }
                                contentService.dao().save(content);
                                context.getContentIdMap().put(sourceContentId, content.getId());
                                if (content.isLinkContent()) {
                                    linkContents.add(content);
                                }
                                // 添加栏目关系
                                questionAssignMapper.insertBatch(BeanUtils.toBean(classifications, CmsQuestionAssignDO.class));
                            } catch (Exception e) {
                                this.addErrorMessage("导入内容数据`" + sourceContentId + "`失败：" + e.getMessage());
                                log.error("Import content `{}` failed: {}", sourceContentId, e.getMessage(), e);
                            }
                        });
                    });
                    // 导入关联内容数据
                    AsyncTaskManager.setTaskTenPercentProgressInfo("正在导入关联内容数据");
                    files = context.readDataFiles(CmsContentRelaDO.TABLE_NAME);
                    files.forEach(file -> {
                        List<CmsContentRelaDO> list = JsonUtils.parseArray(file, CmsContentRelaDO.class);
                        list.forEach(content -> {
                            Long sourceContentId = content.getContentId();
                            Long sourceRelaContentId = content.getRelaContentId();
                            try {
                                content.setId(IdUtils.getSnowflakeId());
                                content.setSiteId(site.getId());
                                content.setContentId(context.getContentIdMap().get(sourceContentId));
                                content.setRelaContentId(context.getContentIdMap().get(sourceRelaContentId));
                                content.setCreator(operator.toString());
                                contentRelaService.createContentRela(content);
                            } catch (Exception e) {
                                this.addErrorMessage("导入关联内容数据`" + sourceContentId + "`失败：" + e.getMessage());
                                log.error("Import content rela data failed: {}", sourceContentId, e);
                            }
                        });
                    });
                    // 处理链接栏目的内部链接地址
                    linkCatalogs.forEach(catalog -> {
                        String iurl = context.dealInternalUrl(catalog.getRedirectUrl());
                        CmsColumnDO catalogReq = new CmsColumnDO().setRedirectUrl(iurl).setId(catalog.getId());
                        catalogService.updateColumnManager(catalogReq);
                    });
                    linkContents.forEach(content -> {
                        String iurl = context.dealInternalUrl(content.getRedirectUrl());
                        contentService.dao().lambdaUpdate().set(CmsContentDO::getRedirectUrl, iurl)
                                .eq(CmsContentDO::getId, content.getId()).update();
                    });
                    // 其他模块数据处理
                    contentCoreHandlers.forEach(h -> h.onSiteImport(context));
                    // 复制文件
                    context.copySiteFiles();
                } catch (Exception e) {
                    AsyncTaskManager.addErrMessage(e.getMessage());
                    log.error("Import site theme failed: {}", site.getId(), e);
                } finally {
                    FileUtils.deleteDirectory(new File(destDir));
                    this.setProgressInfo(100, "导入完成");
                }
            }
        };
        asyncTask.setType("SiteTheme");
        asyncTask.setTaskId("SiteThemeImport-" + site.getId());
        this.asyncTaskManager.execute(asyncTask);
        return asyncTask;
    }

    public static final String ThemeZipPath = "_export/SiteTheme.zip";

    public AsyncTask exportSiteTheme(CmsSiteDO site) {
        AsyncTask asyncTask = new AsyncTask() {

            @Override
            public void run0() throws Exception {
                String siteResourceRoot = SiteUtils.getSiteResourceRoot(site);
                SiteExportContext context = new SiteExportContext(site);
                // cms_site
                {
                    AsyncTaskManager.setTaskTenPercentProgressInfo("正在导出站点数据");
                    String json = JsonUtils.toJsonString(site);
                    context.saveData(CmsSiteDO.TABLE_NAME, json);
                    // 记录资源引用
                    InternalURL internalURL = InternalUrlUtils.parseInternalUrl(site.getLogo());
                    if (Objects.nonNull(internalURL)) {
                        context.getResourceIds().add(internalURL.getId());
                    }
                }
                // cms_site_property
                {
                    AsyncTaskManager.setTaskTenPercentProgressInfo("正在导出站点扩展属性数据");
                    List<CmsSitePropertyDO> list = sitePropertyService.selectListBySiteId(site.getId());

                    String json = JsonUtils.toJsonString(list);
                    context.saveData(CmsSitePropertyDO.TABLE_NAME, json);
                }
                List<String> catalogPaths = new ArrayList<>();
                // cms_catalog
                {
                    AsyncTaskManager.setTaskTenPercentProgressInfo("正在导出栏目数据");
                    LambdaQueryWrapper<CmsColumnDO> query = new LambdaQueryWrapperX<CmsColumnDO>()
                            .eq(CmsColumnDO::getSiteId, site.getId())
                            .orderByAsc(CmsColumnDO::getParentList);// 必须保证顺序
                    List<CmsColumnDO> list = catalogService.selectListByQuery(query);

                    String json = JsonUtils.toJsonString(list);
                    context.saveData(CmsColumnDO.TABLE_NAME, json);
                    list.forEach(catalog -> {
                        InternalURL internalURL = InternalUrlUtils.parseInternalUrl(catalog.getLogo());
                        if (Objects.nonNull(internalURL)) {
                            context.getResourceIds().add(internalURL.getId());
                        }
                        catalogPaths.add(catalog.getClassUrl());
                    });
                }
                // cms_page_widget
                {
                    AsyncTaskManager.setTaskTenPercentProgressInfo("正在导出页面部件数据");
                    List<CmsPageWidgetDO> list = pageWidgetService.selectListByQuery(
                            new LambdaQueryWrapperX<CmsPageWidgetDO>()
                                    .eq(CmsPageWidgetDO::getSiteId, site.getId()));

                    String json = JsonUtils.toJsonString(list);
                    context.saveData(CmsPageWidgetDO.TABLE_NAME, json);
                }
                // cms_content
                {
                    AsyncTaskManager.setTaskTenPercentProgressInfo("正在导出内容数据");
                    long offset = 0;
                    int pageSize = 200;
                    int fileIndex = 1;
                    while (true) {
                        LambdaQueryWrapper<CmsContentDO> q = new LambdaQueryWrapper<CmsContentDO>()
                                .eq(CmsContentDO::getSiteId, site.getId())
                                .gt(CmsContentDO::getId, offset)
                                .orderByAsc(CmsContentDO::getId);
                        Page<CmsContentDO> page = contentService.dao().page(new Page<>(1, pageSize, false), q);
                        if (!page.getRecords().isEmpty()) {
                            context.saveData(CmsContentDO.TABLE_NAME, JsonUtils.toJsonString(page.getRecords()), fileIndex);
                            offset = page.getRecords().get(page.getRecords().size() - 1).getId();
                            fileIndex++;
                            page.getRecords().forEach(content -> {
                                if (Objects.nonNull(content.getImages())) {
                                    content.getImages().forEach(img -> {
                                        InternalURL internalURL = InternalUrlUtils.parseInternalUrl(img);
                                        if (Objects.nonNull(internalURL)) {
                                            context.getResourceIds().add(internalURL.getId());
                                        }
                                    });
                                }
                            });
                            if (page.getRecords().size() < pageSize) {
                                break;
                            }
                        } else {
                            break;
                        }
                    }
                }
                // cms_content_rela
                {
                    AsyncTaskManager.setTaskTenPercentProgressInfo("正在导出关联内容数据");
                    long offset = 0;
                    int pageSize = 200;
                    int fileIndex = 1;
                    while (true) {
                        LambdaQueryWrapper<CmsContentRelaDO> q = new LambdaQueryWrapper<CmsContentRelaDO>()
                                .eq(CmsContentRelaDO::getSiteId, site.getId())
                                .gt(CmsContentRelaDO::getId, offset)
                                .orderByAsc(CmsContentRelaDO::getId);
                        PageParam param = new PageParam().setPageNo(1).setPageSize(pageSize);
                        PageResult<CmsContentRelaDO> page = contentRelaService.selectPageByQuery(param, q);
                        if (!page.getList().isEmpty()) {
                            context.saveData(CmsContentRelaDO.TABLE_NAME, JsonUtils.toJsonString(page.getList()), fileIndex);
                            offset = page.getList().get(page.getList().size() - 1).getId();
                            fileIndex++;
                            if (page.getList().size() < pageSize) {
                                break;
                            }
                        } else {
                            break;
                        }
                    }
                }
                // 导出关联资源cms_resource
                {
                    AsyncTaskManager.setTaskTenPercentProgressInfo("正在导出素材数据");
                    long offset = 0;
                    int pageSize = 200;
                    int fileIndex = 1;
                    while (true) {
                        LambdaQueryWrapper<CmsResourceDO> q = new LambdaQueryWrapper<CmsResourceDO>()
                                .eq(CmsResourceDO::getSiteId, site.getId())
                                .gt(CmsResourceDO::getId, offset)
                                .orderByAsc(CmsResourceDO::getId);
                        PageParam param = new PageParam().setPageNo(1).setPageSize(pageSize);
                        PageResult<CmsResourceDO> page = resourceService.selectPageByQuery(param, q);
                        if (!page.getList().isEmpty()) {
                            context.saveData(CmsResourceDO.TABLE_NAME, JsonUtils.toJsonString(page.getList()), fileIndex);
                            offset = page.getList().get(page.getList().size() - 1).getId();
                            fileIndex++;
                            if (page.getList().size() < pageSize) {
                                break;
                            }
                        } else {
                            break;
                        }
                    }
                }
                // cms_publishpipe
                AsyncTaskManager.setTaskTenPercentProgressInfo("正在导出发布通道数据");
                List<CmsPublishPipeDO> publishPipes = publishPipeService.selectListBySiteId(site.getId());

                context.saveData(CmsPublishPipeDO.TABLE_NAME, JsonUtils.toJsonString(publishPipes));
                // 发布通道模板资源保存到导出临时目录
                final String resourceRoot = CmsConfig.getResourceRoot();
                publishPipes.forEach(pp -> {
                    String ppPath = SiteUtils.getSitePublishPipePath(site.getPath(), pp.getCode());
                    File[] files = new File(resourceRoot + ppPath).listFiles((dir, name) -> {
                        // 过滤掉栏目目录和include目录
                        for (String catalogPath : catalogPaths) {
                            if (catalogPath.startsWith(name + "/") || "include".equals(name)) {
                                return false;
                            }
                        }
                        return true;
                    });
                    if (files != null) {
                        for (File file : files) {
                            context.saveFile(file, file.getAbsolutePath().substring(resourceRoot.length()));
                        }
                    }
                });
                // 素材资源目录复制到导出临时目录
                context.saveFile(new File(siteResourceRoot + IResourceType.UploadResourceDirectory),
                        SiteUtils.getSiteResourcePath(site.getPath()) + IResourceType.UploadResourceDirectory);
                // 其他模块数据处理
                contentCoreHandlers.forEach(h -> h.onSiteExport(context));
                // ############ 导出压缩文件 #################
                context.createZipFile(ThemeZipPath);
//                context.clearTempFiles();
                AsyncTaskManager.setTaskProgressInfo(100, "导出成功");
            }
        };
        asyncTask.setType("SiteTheme");
        asyncTask.setTaskId("SiteThemeExport-" + site.getId());
        this.asyncTaskManager.execute(asyncTask);
        return asyncTask;
    }
}
