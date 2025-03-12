package cn.iocoder.yudao.module.cms.service.core;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.publishPipe.CmsPublishPipeDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.cms.fixed.ContentStatus;
import cn.iocoder.yudao.module.cms.mq.ContentSendMessage;
import cn.iocoder.yudao.module.cms.service.internal.impl.InternalDataType_Content;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import cn.iocoder.yudao.module.cms.mq.CatalogSendMessage;
import cn.iocoder.yudao.module.cms.mq.dto.MqCatalogDTO;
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

    private final CmsContentService contentService;

    private final CmsPublishPipeService publishPipeService;

    private final AsyncTaskManager asyncTaskManager;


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
        MqCatalogDTO targetCatalog = message.getTargetCatalog();
        int pageSize = 200;
        for (MqCatalogDTO mergeCatalog : message.getMergeCatalogs()) {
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
        final Long contentId = message.getContent().getId();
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
