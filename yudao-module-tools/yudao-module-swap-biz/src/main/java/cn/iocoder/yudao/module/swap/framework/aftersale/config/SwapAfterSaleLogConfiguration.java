package cn.iocoder.yudao.module.swap.framework.aftersale.config;

import cn.iocoder.yudao.module.swap.framework.aftersale.core.aop.SwapAfterSaleLogAspect;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Lilia
 * @Description swap 模块的 afterSaleLog 组件的 Configuration
 * @date 2025/7/23 23:56
 **/
@Configuration(proxyBeanMethods = false)
public class SwapAfterSaleLogConfiguration {

    @Bean
    public SwapAfterSaleLogAspect swapAfterSaleLogAspect() {
        return new SwapAfterSaleLogAspect();
    }

}
