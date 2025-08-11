package cn.iocoder.yudao.module.search.framework.web;

import cn.iocoder.yudao.framework.swagger.config.YudaoSpringDocAutoConfiguration;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/18 13:10
 **/
@Configuration(proxyBeanMethods = false)
public class SearchWebConfiguration {

    /**
     * search 模块的 API 分组
     */
    @Bean
    public GroupedOpenApi searchGroupedOpenApi() {
        return YudaoSpringDocAutoConfiguration.buildGroupedOpenApi("search");
    }

}