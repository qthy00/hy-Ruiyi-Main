package cn.iocoder.yudao.module.statistic;

import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.cms.api.content.CmsContentApi;
import cn.iocoder.yudao.module.cms.fixed.ContentStatus;
import cn.iocoder.yudao.module.statistic.dal.dataobject.userContentStat.CmsUserContentStatDO;
import cn.iocoder.yudao.module.statistic.dal.mysql.userContentStat.CmsUserContentStatMapper;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.scheduling.support.PeriodicTrigger;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author Lilia
 * @Description 后台用户内容数量状态分组统计，5分钟定时更新有变更的栏目数据到数据库
 * @date 2025/3/4 08:49
 **/
@Slf4j
@Component
@RequiredArgsConstructor
public class UserContentCountByStatus implements CommandLineRunner {

    private final CmsContentApi contentService;

    private final AdminUserApi userService;

    private final CmsUserContentStatMapper userContentStatMapper;

    private final ThreadPoolTaskScheduler threadPoolTaskScheduler;

    /**
     * <userName, List<siteId>>
     */
    private static final Map<String, Set<Long>> changes = new HashMap<>();

    public synchronized void triggerChange(String userName, Long siteId) {
        if (changes.containsKey(userName)) {
            changes.get(userName).add(siteId);
        } else {
            Set<Long> set = new HashSet<>();
            set.add(siteId);
            changes.put(userName, set);
        }
    }

    private synchronized Map<String, Set<Long>> getChangeUserIdsAndClear() {
        if (changes.isEmpty()) {
            return null;
        }
        Map<String, Set<Long>> collect = changes.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        changes.clear();
        return collect;
    }

    private void update() {
        Map<String, Set<Long>> map = getChangeUserIdsAndClear();
        if (Objects.nonNull(map) && !map.isEmpty()) {
            long s = System.currentTimeMillis();
            map.forEach((uname, siteIds) -> {
                AdminUserRespDTO user = this.userService.getUserByName(uname);
                if (Objects.nonNull(user)) {
                    siteIds.forEach(siteId -> {
                        boolean insert = false;
                        CmsUserContentStatDO stat = this.userContentStatMapper.selectById(uname);
                        if (Objects.isNull(stat)) {
                            stat = new CmsUserContentStatDO();
                            stat.setUserId(user.getId());
                            stat.setUserName(user.getUsername());
                            stat.setSiteId(siteId);
                            insert = true;
                        }
                        List<String> allStatus = ContentStatus.all();
                        for (String status : allStatus) {
                            Long total = contentService.selectCountBySiteId(0,siteId,stat.getUserName(), status);
                            stat.changeStatusTotal(status, total.intValue());
                        }
                        if (insert) {
                            this.userContentStatMapper.insert(stat);
                        } else {
                            this.userContentStatMapper.updateById(stat);
                        }
                    });
                }
            });
            log.info("Stat user content by status cost: {} ms", System.currentTimeMillis() - s);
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
