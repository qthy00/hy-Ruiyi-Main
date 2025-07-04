package cn.iocoder.yudao.module.cms.job;

import cn.iocoder.yudao.framework.quartz.core.handler.JobHandler;
import cn.iocoder.yudao.framework.tenant.core.job.TenantJob;
import cn.iocoder.yudao.module.cms.service.ContentDynamicDataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description 每5分钟更新记录的动态数据缓存到数据库
 * @date 2025/7/4 10:51
 **/
@Slf4j
@RequiredArgsConstructor
@Component(JobHandler.BEAN_PREFIX + CmsDynamicDataToDBJob.JOB_NAME)
public class CmsDynamicDataToDBJob implements JobHandler {

    static final String JOB_NAME = "CmsDynamicDataJobHandler";

    private final ContentDynamicDataService contentDynamicDataService;

    public String getId() {
        return JOB_NAME;
    }

    public String getName() {
        return "Cms内容信息统计数据入库";
    }

    @Override
    @TenantJob
    public String execute(String param) throws Exception {
        long s = System.currentTimeMillis();
        contentDynamicDataService.saveDynamicDataToDB();
        return String.format("Cms内容信息统计数据入库完成，耗时：%s 毫秒", System.currentTimeMillis() - s);
    }
}
