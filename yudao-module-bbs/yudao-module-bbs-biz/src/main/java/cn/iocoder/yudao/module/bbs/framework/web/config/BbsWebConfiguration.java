package cn.iocoder.yudao.module.bbs.framework.web.config;

import cn.iocoder.yudao.framework.swagger.config.YudaoSpringDocAutoConfiguration;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Lilia
 * @Description BBS模块的 web 组件的 Configuration
 * @date 2024-12-08 0:01
 **/
@Configuration(proxyBeanMethods = false)
public class BbsWebConfiguration {

    /**
     * BBS模块的 API 分组
     */
    @Bean
    public GroupedOpenApi bbsGroupedOpenApi() {
        return YudaoSpringDocAutoConfiguration.buildGroupedOpenApi("bbs");
    }

}
