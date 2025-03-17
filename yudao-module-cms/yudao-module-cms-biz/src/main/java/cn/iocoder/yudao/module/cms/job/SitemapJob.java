package cn.iocoder.yudao.module.cms.job;

import cn.iocoder.yudao.framework.quartz.core.handler.JobHandler;
import cn.iocoder.yudao.framework.tenant.core.job.TenantJob;
import cn.iocoder.yudao.module.cms.service.baidu.BaiduSitemapService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description 站点地图定时更新任务
 * @date 2025/3/13 20:50
 **/
@RequiredArgsConstructor
@Component(JobHandler.BEAN_PREFIX + SitemapJob.JOB_NAME)
public class SitemapJob implements JobHandler {

    static final String JOB_NAME = "SiteMapJobHandler";

    private final BaiduSitemapService bdSitemapService;

    public String getId() {
        return JOB_NAME;
    }

    public String getName() {
        return "站点地图定时更新任务";
    }

    @Override
    @TenantJob
    public String execute(String param) {
        long s = System.currentTimeMillis();
        this.bdSitemapService.generateSitemapXml();
        return String.format("站点地图已更新，耗时：%s 毫秒", System.currentTimeMillis() - s);
    }
}
