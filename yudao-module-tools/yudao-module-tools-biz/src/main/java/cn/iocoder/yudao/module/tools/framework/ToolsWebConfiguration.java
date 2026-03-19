package cn.iocoder.yudao.module.tools.framework;

import cn.iocoder.yudao.framework.swagger.config.YudaoSpringDocAutoConfiguration;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Lilia
 * @Description 工具模块的 web 组件的 Configuration
 * @date 2025/10/11 10:22
 **/
@Configuration(proxyBeanMethods = false)
public class ToolsWebConfiguration {

    /**
     * 工具模块的 API 分组
     */
    @Bean
    public GroupedOpenApi toolsGroupedOpenApi() {
        return YudaoSpringDocAutoConfiguration.buildGroupedOpenApi("tools");
    }
}

