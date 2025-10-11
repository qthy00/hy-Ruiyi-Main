package cn.iocoder.yudao.module.activation.framework;

import cn.iocoder.yudao.framework.swagger.config.YudaoSpringDocAutoConfiguration;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Lilia
 * @Description 激活码模块的 web 组件的 Configuration
 * @date 2025/10/11 10:22
 **/
@Configuration(proxyBeanMethods = false)
public class ActivationWebConfiguration {

    /**
     * 激活码模块的 API 分组
     */
    @Bean
    public GroupedOpenApi activationGroupedOpenApi() {
        return YudaoSpringDocAutoConfiguration.buildGroupedOpenApi("activation");
    }
}

