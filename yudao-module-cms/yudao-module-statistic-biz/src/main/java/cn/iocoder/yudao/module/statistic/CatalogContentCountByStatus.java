package cn.iocoder.yudao.module.statistic;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.cms.api.catalog.CmsCatalogApi;
import cn.iocoder.yudao.module.cms.api.catalog.dto.CmsCatalogDTO;
import cn.iocoder.yudao.module.cms.api.content.CmsContentApi;
import cn.iocoder.yudao.module.cms.fixed.ContentStatus;
import cn.iocoder.yudao.module.statistic.dal.dataobject.catalogContentStat.CmsCatalogContentStatDO;
import cn.iocoder.yudao.module.statistic.dal.mysql.catalogContentStat.CmsCatalogContentStatMapper;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.scheduling.support.PeriodicTrigger;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * @author Lilia
 * @Description 栏目内容数量状态分组统计，5分钟定时更新有变更的栏目数据到数据库
 * @date 2025/3/4 08:13
 **/

@Slf4j
@Component
@RequiredArgsConstructor
public class CatalogContentCountByStatus implements CommandLineRunner {

    private static final Set<Long> changeCatalogIds = new HashSet<>();
    private final CmsCatalogApi catalogService;
    private final CmsContentApi contentService;
    private final CmsCatalogContentStatMapper catalogContentStatMapper;
    private final ThreadPoolTaskScheduler threadPoolTaskScheduler;

    public synchronized void triggerChange(Long catalogId) {
        if (IdUtils.validate(catalogId)) {
            changeCatalogIds.add(catalogId);
        }
    }

    private synchronized Long[] getChangeCatalogIdsAndClear() {
        if (changeCatalogIds.isEmpty()) {
            return null;
        }
        Long[] catalogIds = changeCatalogIds.toArray(Long[]::new);
        changeCatalogIds.clear();
        return catalogIds;
    }

    private void update() {
        Long[] catalogIds = getChangeCatalogIdsAndClear();
        if (Objects.nonNull(catalogIds)) {
            long s = System.currentTimeMillis();
            for (Long catalogId : catalogIds) {
                CmsCatalogDTO catalog = this.catalogService.getCatalog(catalogId);
                if (Objects.isNull(catalog)) {
                    continue;
                }
                boolean insert = false;
                CmsCatalogContentStatDO stat = this.catalogContentStatMapper.selectById(catalogId);
                if (Objects.isNull(stat)) {
                    stat = new CmsCatalogContentStatDO();
                    stat.setCatalogId(catalogId);
                    stat.setSiteId(catalog.getSiteId());
                    insert = true;
                }
                List<String> allStatus = ContentStatus.all();
                for (String status : allStatus) {

                    Long total = contentService.selectCountByCatalogIdAndStatus(catalogId, status);

                    stat.changeStatusTotal(status, total.intValue());
                }
                if (insert) {
                    this.catalogContentStatMapper.insert(stat);
                } else {
                    this.catalogContentStatMapper.updateById(stat);
                }
            }
            log.info("Stat catalog content by status cost: {} ms", System.currentTimeMillis() - s);
        }
    }

    @PreDestroy
    @TenantIgnore
    public void preDestroy() {
        this.update();
    }

    @Override
    @TenantIgnore
    public void run(String... args) throws Exception {
        threadPoolTaskScheduler.schedule(this::update, new PeriodicTrigger(Duration.ofSeconds(300)));
    }
}
