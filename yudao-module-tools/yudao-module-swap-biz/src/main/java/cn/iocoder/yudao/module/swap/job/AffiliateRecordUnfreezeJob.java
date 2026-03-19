package cn.iocoder.yudao.module.swap.job;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.quartz.core.handler.JobHandler;
import cn.iocoder.yudao.framework.tenant.core.job.TenantJob;
import cn.iocoder.yudao.module.swap.service.affiliate.SwapAffiliateRecordService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;


/**
 * @author Lilia
 * @Description 佣金解冻 Job
 * @date 2025/8/10 01:46
 **/
@Component
public class AffiliateRecordUnfreezeJob implements JobHandler {

    @Resource
    private SwapAffiliateRecordService affiliateRecordService;

    @Override
    @TenantJob
    public String execute(String param) {
        int count = affiliateRecordService.unfreezeRecord();
        return StrUtil.format("解冻佣金 {} 个", count);
    }

}
