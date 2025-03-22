package cn.iocoder.yudao.module.cms.service.core;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.BCmsContent;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.contentRela.CmsContentRelaDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.publishPipe.CmsPublishPipeDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.resource.CmsResourceDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.siteProperty.CmsSitePropertyDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.template.CmsTemplateDO;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.cms.fixed.ContentStatus;
import cn.iocoder.yudao.module.cms.mq.message.ContentSendMessage;
import cn.iocoder.yudao.module.cms.service.advertisement.CmsPageWidgetService;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.contentRela.CmsContentRelaService;
import cn.iocoder.yudao.module.cms.service.internal.impl.InternalDataType_Content;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceService;
import cn.iocoder.yudao.module.cms.service.siteProperty.CmsSitePropertyService;
import cn.iocoder.yudao.module.cms.service.template.CmsTemplateService;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import cn.iocoder.yudao.module.cms.mq.message.CatalogSendMessage;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.utils.SiteUtils;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/3 18:39
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class ContentCoreService {

    private final CmsSiteService siteService;

    private final CmsSitePropertyService sitePropertyService;

    private final CmsColumnService catalogService;

    private final CmsContentService contentService;

    private final CmsPublishPipeService publishPipeService;

    private final CmsPageWidgetService pageWidgetService;

    private final CmsResourceService resourceService;

    private final CmsTemplateService templateService;

    private final CmsContentRelaService contentRelaService;

    private final AsyncTaskManager asyncTaskManager;


    public void beforeSiteDelete(CmsSiteDO site) {
        Long siteId = site.getId();
        int pageSize = 500;
        // 删除发布通道
        this.publishPipeService.deletePublishPipeBySite(site);
        // 删除页面部件
        AsyncTaskManager.setTaskProgressInfo(90, "正在删除页面部件数据");
        this.pageWidgetService.deletePageWidgetBySiteId(siteId);
        // 删除内容数据
        try {
            long total = this.contentService.dao().countBySiteId(siteId);
            for (long i = 0; i * pageSize < total; i++) {
                AsyncTaskManager.setTaskProgressInfo((int)  (i * pageSize * 100 / total), "正在删除内容数据：" + (i * pageSize) + "/" + total);
                List<Long> contentIds = this.contentService.dao()
                        .pageBySiteId(
                                new Page<>(0, pageSize, false),
                                siteId,
                                List.of(CmsContentDO::getId)
                        ).getRecords().stream().map(CmsContentDO::getId).toList();
                this.contentService.dao().removeBatchByIds(contentIds);
            }
            // 删除备份内容数据
            total = this.contentService.dao().countBackupBySiteId(siteId);
            for (long i = 0; i * pageSize < total; i++) {
                AsyncTaskManager.setTaskProgressInfo((int)  (i * pageSize * 100 / total), "正在删除内容备份数据：" + (i * pageSize) + "/" + total);
                List<Long> backupIds = this.contentService.dao()
                        .pageBackupBySiteId(
                                new Page<>(0, pageSize, false),
                                siteId,
                                List.of(BCmsContent::getContentId)
                        ).getRecords().stream().map(BCmsContent::getBackupId).toList();
                this.contentService.dao().removeBackupBatchByIds(backupIds);
            }
        } catch (Exception e) {
            AsyncTaskManager.addErrMessage("删除内容错误：" + e.getMessage());
            log.error("Delete cms_content failed on site[{}] delete.", siteId, e);
        }
        // 删除资源数据
        try {
            long total = this.resourceService.selectCountBySiteId(siteId);
            for (long i = 0; i * pageSize < total; i++) {
                AsyncTaskManager.setTaskProgressInfo((int)  (i * pageSize * 100 / total), "正在删除资源数据：" + (i * pageSize) + "/" + total);
                LambdaQueryWrapper<CmsResourceDO> wrapper = new LambdaQueryWrapper<CmsResourceDO>()
                        .eq(CmsResourceDO::getSiteId, siteId).last("limit " + pageSize);
                this.resourceService.deleteByQuery(wrapper);
            }
        } catch (Exception e) {
            AsyncTaskManager.addErrMessage("删除资源数据错误：" + e.getMessage());
            log.error("Delete cms_resource failed on site[{}] delete.", siteId, e);
        }
        // 删除栏目
        try {
            long total = this.catalogService.selectCountBySiteId(siteId);

            for (long i = 0; i * pageSize < total; i++) {
                AsyncTaskManager.setTaskProgressInfo((int)  (i * pageSize * 100 / total), "正在删除栏目数据：" + (i * pageSize) + "/" + total);
                LambdaQueryWrapper<CmsColumnDO> query = new LambdaQueryWrapper<CmsColumnDO>()
                        .eq(CmsColumnDO::getSiteId, siteId).last("limit " + pageSize);
                this.catalogService.deleteByQuery(query);
            }
        } catch (Exception e) {
            AsyncTaskManager.addErrMessage("删除栏目数据错误：" + e.getMessage());
            log.error("Delete cms_resource failed on site[{}] delete.", siteId, e);
        }
        // 删除站点扩展属性
        try {
            long total = this.sitePropertyService.selectCountBySiteId(siteId);
            for (long i = 0; i * pageSize < total; i++) {
                AsyncTaskManager.setTaskProgressInfo((int)  (i * pageSize * 100 / total), "正在删除站点扩展属性数据：" + (i * pageSize) + "/" + total);
                LambdaQueryWrapper<CmsSitePropertyDO> query = new LambdaQueryWrapper<CmsSitePropertyDO>()
                        .eq(CmsSitePropertyDO::getSiteId, siteId).last("limit " + pageSize);
                this.sitePropertyService.deleteByQuery(query);
            }
        } catch (Exception e) {
            AsyncTaskManager.addErrMessage("删除站点扩展属性错误：" + e.getMessage());
            log.error("Delete site properties failed on site[{}] delete.", siteId, e);
        }
        // 删除模板数据
        try {
            long total = this.templateService.selectCountBySiteId(siteId);
            for (long i = 0; i * pageSize < total; i++) {
                AsyncTaskManager.setTaskProgressInfo((int)  (i * pageSize * 100 / total), "正在删除模板数据：" + (i * pageSize) + "/" + total);
                LambdaQueryWrapper<CmsTemplateDO> wrapper = new LambdaQueryWrapper<CmsTemplateDO>()
                        .eq(CmsTemplateDO::getSiteId, siteId).last("limit " + pageSize);
                this.templateService.deleteByQuery(wrapper);
            }
        } catch (Exception e) {
            AsyncTaskManager.addErrMessage("删除模板数据错误：" + e.getMessage());
            log.error("Delete templates failed on site[{}] delete.", siteId, e);
        }
        // 删除内容关联表数据
        try {
            long total = this.contentRelaService.selectCountBySiteId(siteId);
            for (long i = 0; i * pageSize < total; i++) {
                AsyncTaskManager.setTaskProgressInfo((int)  (i * pageSize * 100 / total), "正在内容关联表数据：" + (i * pageSize) + "/" + total);
                LambdaQueryWrapper<CmsContentRelaDO> wrapper = new LambdaQueryWrapper<CmsContentRelaDO>()
                        .eq(CmsContentRelaDO::getSiteId, siteId).last("limit " + pageSize);
                this.contentRelaService.deleteByQuery(wrapper);
            }
        } catch (Exception e) {
            AsyncTaskManager.addErrMessage("删除内容关联表数据错误：" + e.getMessage());
            log.error("Delete content relatives failed on site[{}] delete.", siteId, e);
        }
    }

    public void afterSiteDelete(CmsSiteDO site) {
        this.publishPipeService.deletePublishPipeBySite(site);
    }

    public void afterCatalogSave(CatalogSendMessage message) {
        // 栏目路径变更，各发布通道路径变更
        if (!message.getOldPath().equals(message.getPath())) {
            List<CmsPublishPipeDO> publishPipes = this.publishPipeService.getPublishPipeList(message.getSiteId());
            if (!publishPipes.isEmpty()) {
                CmsSiteDO site = this.siteService.getSite(message.getSiteId());
                for (CmsPublishPipeDO publishPipe : publishPipes) {
                    String siteRoot = SiteUtils.getSiteRoot(site, publishPipe.getCode());
                    String from = siteRoot + message.getOldPath();
                    String to = siteRoot + message.getPath();
                    try {
                        Files.move(Paths.get(from), Paths.get(to), StandardCopyOption.REPLACE_EXISTING);
                    } catch (IOException e) {
                        log.error("Move {} to {} failed!", from, to);
                    }
                }
            }
        }
    }

    public void onCatalogMergeEvent(CatalogSendMessage message) {
        CmsColumnDO targetCatalog = message.getTargetCatalog();
        int pageSize = 200;
        for (CmsColumnDO mergeCatalog : message.getMergeCatalogs()) {
            long lastContentId = 0;
            long count = 0;
            long total = contentService.dao().lambdaQuery()
                    .eq(CmsContentDO::getCatalogId, mergeCatalog.getId())
                    .count();
            if (total == 0) {
                continue;
            }
            while (true) {
                LambdaQueryWrapper<CmsContentDO> q = new LambdaQueryWrapper<CmsContentDO>()
                        .eq(CmsContentDO::getCatalogId, mergeCatalog.getId())
                        .gt(CmsContentDO::getId, lastContentId)
                        .orderByAsc(CmsContentDO::getId);
                Page<CmsContentDO> page = contentService.dao().page(new Page<>(0, pageSize, false), q);
                if (!page.getRecords().isEmpty()) {
                    for (CmsContentDO content : page.getRecords()) {
                        AsyncTaskManager.setTaskProgressInfo((int) (count * 100 / total),
                                "正在合并内容：" + mergeCatalog.getName() + "[" + count + " / " + total + "]");
                        this.contentService.moveContent(content, BeanUtils.toBean(targetCatalog, CmsColumnDO.class), message.getOperator());
                        count++;
                    }
                    lastContentId = page.getRecords().get(page.getRecords().size() - 1).getId();
                }
                if (page.getRecords().size() < pageSize) {
                    break;
                }
            }
        }
    }

    public void afterContentOffline(ContentSendMessage message) {
        final Long contentId = message.getContent().getContentEntity().getId();
        asyncTaskManager.execute(() -> {
            // 映射关联内容同步下线
            List<CmsContentDO> mappingList = contentService.dao().lambdaQuery()
                    .gt(CmsContentDO::getCopyType, ContentCopyType.Mapping)
                    .eq(CmsContentDO::getCopyId, contentId).list();
            for (CmsContentDO c : mappingList) {
                if (ContentStatus.PUBLISHED.equals(c.getStatus())) {
                    contentService.deleteStaticFiles(c);
                }
                c.setStatus(ContentStatus.OFFLINE);
            }
            contentService.dao().updateBatchById(mappingList);
            // 标题内容同步下线
            String internalUrl = InternalUrlUtils.getInternalUrl(InternalDataType_Content.ID, contentId);
            List<CmsContentDO> linkList = contentService.dao().lambdaQuery().eq(CmsContentDO::getLinkFlag, YesOrNo.YES)
                    .eq(CmsContentDO::getRedirectUrl, internalUrl).list();
            for (CmsContentDO c : linkList) {
                c.setStatus(ContentStatus.OFFLINE);
            }
            mappingList.addAll(linkList);
            contentService.dao().updateBatchById(mappingList);
        });
    }



}
