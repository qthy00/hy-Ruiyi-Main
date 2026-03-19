package cn.iocoder.yudao.module.cms.job;

import cn.iocoder.yudao.module.cms.config.CmsConfig;
import cn.iocoder.yudao.module.cms.dal.redis.FileMonitoredDAO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;

/**
 * @author Lilia
 * @Description
 * @date 2025/11/25 12:08
 **/
@Component
@Slf4j
public class SchedulerFileCacheCleanJob {

    private  final FileMonitoredDAO fileMonitoredDAO;

    public SchedulerFileCacheCleanJob(FileMonitoredDAO fileMonitoredDAO){
        this.fileMonitoredDAO = fileMonitoredDAO;
    }

    private final String fileDir = CmsConfig.getResourcePreview();

    //默认每晚3点执行一次
    @Scheduled(cron = "${cache.clean.cron:0 0 3 * * ?}")
    public void clean() {
        log.info("Cms File Cache clean start");
        fileMonitoredDAO.cleanCache();
        try {
            FileUtils.deleteDirectory(new File(fileDir));
        } catch (IOException e) {
            log.error("Cms File delete directory Failed");
        }
        log.info("Cms File Cache clean end");
    }
}
