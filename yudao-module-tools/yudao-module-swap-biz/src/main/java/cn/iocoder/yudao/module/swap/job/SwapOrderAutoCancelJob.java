package cn.iocoder.yudao.module.swap.job;

import cn.iocoder.yudao.framework.quartz.core.handler.JobHandler;
import cn.iocoder.yudao.framework.tenant.core.job.TenantJob;
import cn.iocoder.yudao.module.swap.service.order.SwapOrderUpdateService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * 交易订单的自动过期 Job
 *
 * @author 芋道源码
 */
@Component
public class SwapOrderAutoCancelJob implements JobHandler {

    @Resource
    private SwapOrderUpdateService swapOrderUpdateService;

    @Override
    @TenantJob
    public String execute(String param) {
        int count = swapOrderUpdateService.cancelOrderBySystem();
        return String.format("过期订单 %s 个", count);
    }

}
