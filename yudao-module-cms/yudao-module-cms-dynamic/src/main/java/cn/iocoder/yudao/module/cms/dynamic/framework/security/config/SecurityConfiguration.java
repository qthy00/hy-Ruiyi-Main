package cn.iocoder.yudao.module.cms.dynamic.framework.security.config;

import cn.iocoder.yudao.framework.security.config.AuthorizeRequestsCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;

/**
 * @author Lilia
 * @Description
 * @date 2025/4/3 13:58
 **/
@Configuration(proxyBeanMethods = false, value = "cmsDynamicSecurityConfiguration")
public class SecurityConfiguration {

    @Bean("cmsDynamicAuthorizeRequestsCustomizer")
    public AuthorizeRequestsCustomizer authorizeRequestsCustomizer() {
        return new AuthorizeRequestsCustomizer() {

            @Override
            public void customize(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry registry) {
                // 自定义动态页面
                registry.requestMatchers("/dynamic/page/**").permitAll();

            }
        };
    }
}
