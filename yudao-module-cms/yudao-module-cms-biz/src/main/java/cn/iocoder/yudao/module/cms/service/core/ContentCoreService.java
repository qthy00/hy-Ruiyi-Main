package cn.iocoder.yudao.module.cms.service.core;

import cn.iocoder.yudao.module.cms.dal.dataobject.publishPipe.CmsPublishPipeDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.mq.message.CatalogSendMessage;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.utils.SiteUtils;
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

    private final CmsPublishPipeService publishPipeService;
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
}
