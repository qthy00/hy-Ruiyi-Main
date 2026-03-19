package cn.iocoder.yudao.module.cms.framework.web.config;

import cn.iocoder.yudao.framework.swagger.config.YudaoSpringDocAutoConfiguration;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Lilia
 * @Description  CMS模块的 web 组件的 Configuration
 * @date 2024/4/15 9:18
 **/
@Configuration(proxyBeanMethods = false)
public class CmsWebConfiguration {

    /**
     * cms 模块的 API 分组
     */
    @Bean
    public GroupedOpenApi cmsGroupedOpenApi() {
        return YudaoSpringDocAutoConfiguration.buildGroupedOpenApi("cms");
    }

}
