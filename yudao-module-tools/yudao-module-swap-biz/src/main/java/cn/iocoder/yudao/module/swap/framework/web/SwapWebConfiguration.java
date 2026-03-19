package cn.iocoder.yudao.module.swap.framework.web;

import cn.iocoder.yudao.framework.swagger.config.YudaoSpringDocAutoConfiguration;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Lilia
 * @Description 工具交易模块的 web 组件的 Configuration
 * @date 2025/10/11 10:22
 **/
@Configuration(proxyBeanMethods = false)
public class SwapWebConfiguration {

    /**
     * 工具交易模块的 API 分组
     */
    @Bean
    public GroupedOpenApi swapGroupedOpenApi() {
        return YudaoSpringDocAutoConfiguration.buildGroupedOpenApi("swap");
    }
}

