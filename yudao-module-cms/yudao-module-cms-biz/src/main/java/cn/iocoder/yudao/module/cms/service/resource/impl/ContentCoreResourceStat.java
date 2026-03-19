package cn.iocoder.yudao.module.cms.service.resource.impl;

import cn.iocoder.yudao.framework.common.util.collection.ArrayUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.mysql.column.CmsColumnMapper;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.internal.InternalURL;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceStat;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * @author Lilia
 * @Description 资源引用统计
 * @date 2025/4/12 05:49 
 **/
@RequiredArgsConstructor
@Component(CmsResourceStat.BEAN_PREFIX + ContentCoreResourceStat.TYPE)
public class ContentCoreResourceStat implements CmsResourceStat {

    public static final String TYPE = "ContentCore";

    private final CmsSiteService siteService;

    private final CmsColumnMapper catalogService;

    private final CmsContentService contentService;

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public void statQuotedResource(Long siteId, Map<Long, Long> quotedResources) throws InterruptedException {
        this.siteLogo(siteId, quotedResources);
        this.catalogLogo(siteId, quotedResources);
        this.contentLogo(siteId, quotedResources);
    }

    /**
     * 内容logo引用
     */
    private void contentLogo(Long siteId, Map<Long, Long> quotedResources) throws InterruptedException {
        int pageSize = 1000;
        long lastContentId = 0L;
        int count = 0;
        long total = contentService.dao().lambdaQuery().select(List.of(CmsContentDO::getImages))
                .eq(CmsContentDO::getSiteId, siteId).isNotNull(CmsContentDO::getImages).count();
        while (true) {
            LambdaQueryWrapper<CmsContentDO> q = new LambdaQueryWrapper<CmsContentDO>()
                    .select(List.of(CmsContentDO::getImages))
                    .eq(CmsContentDO::getSiteId, siteId)
                    .isNotNull(CmsContentDO::getImages)
                    .gt(CmsContentDO::getId, lastContentId)
                    .orderByAsc(CmsContentDO::getId);
            Page<CmsContentDO> page = contentService.dao().page(new Page<>(0, pageSize, false), q);
            for (CmsContentDO content : page.getRecords()) {
                AsyncTaskManager.setTaskProgressInfo((int) (count * 100 / total),
                        "正在统计内容LOGO资源引用：" + count + " / " + total + "]");
                lastContentId = content.getId();
                ArrayUtils.mapNotNull(content.getImages(), InternalUrlUtils::parseInternalUrl)
                    .forEach(internalURL -> {
                        quotedResources.compute(internalURL.getId(), (k, v) -> Objects.isNull(v) ? 1 : v + 1);
                    });
                AsyncTaskManager.checkInterrupt();
                count++;
            }
            if (page.getRecords().size() < pageSize) {
                break;
            }
        }
    }

    /**
     * 栏目logo引用
     */
    private void catalogLogo(Long siteId, Map<Long, Long> quotedResources) throws InterruptedException {
        int pageSize = 1000;
        long lastCatalogId = 0L;
        int count = 0;
        long total = catalogService.selectCount(new LambdaQueryWrapperX<CmsColumnDO>()
                        .eq(CmsColumnDO::getSiteId, siteId)
                        .isNotNull(CmsColumnDO::getLogo));
        while (true) {
            LambdaQueryWrapper<CmsColumnDO> q = new LambdaQueryWrapper<CmsColumnDO>()
                    .select(List.of(CmsColumnDO::getLogo))
                    .eq(CmsColumnDO::getSiteId, siteId)
                    .isNotNull(CmsColumnDO::getLogo)
                    .gt(CmsColumnDO::getId, lastCatalogId)
                    .orderByAsc(CmsColumnDO::getId);
            Page<CmsColumnDO> page = catalogService.selectPage(new Page<>(0, pageSize, false), q);
            for (CmsColumnDO catalog : page.getRecords()) {
                AsyncTaskManager.setTaskProgressInfo((int) (count * 100 / total),
                        "正在统计栏目LOGO资源引用：" + count + " / " + total + "]");
                lastCatalogId = catalog.getId();
                InternalURL internalURL = InternalUrlUtils.parseInternalUrl(catalog.getLogo());
                if (Objects.nonNull(internalURL)) {
                    quotedResources.compute(internalURL.getId(), (k, v) -> Objects.isNull(v) ? 1 : v + 1);
                }
                AsyncTaskManager.checkInterrupt();
                count++;
            }
            if (page.getRecords().size() < pageSize) {
                break;
            }
        }
    }

    /**
     * 站点logo引用
     */
    private void siteLogo(Long siteId, Map<Long, Long> quotedResources) {
        CmsSiteDO site = this.siteService.getSite(siteId);
        InternalURL internalURL = InternalUrlUtils.parseInternalUrl(site.getLogo());
        if (Objects.nonNull(internalURL)) {
            quotedResources.compute(internalURL.getId(), (k, v) -> Objects.isNull(v) ? 1 : v + 1);
        }
    }
}
