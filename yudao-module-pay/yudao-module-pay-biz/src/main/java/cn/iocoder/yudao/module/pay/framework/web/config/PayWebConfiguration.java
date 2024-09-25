package cn.iocoder.yudao.module.pay.framework.web.config;

import cn.iocoder.yudao.framework.swagger.config.YudaoSwaggerAutoConfiguration;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Lilia
 * @Description pay 模块的 web 组件的 Configuration
 * @date 2024/4/15 11:36
 **/
@Configuration(proxyBeanMethods = false)
public class PayWebConfiguration {

    /**
     * pay 模块的 API 分组
     */
    @Bean
    public GroupedOpenApi payGroupedOpenApi() {
        return YudaoSwaggerAutoConfiguration.buildGroupedOpenApi("pay");
    }

}
