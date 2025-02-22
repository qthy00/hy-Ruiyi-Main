package cn.iocoder.yudao.module.cms.service.dynamicPage;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

/**
 * @author Lilia
 * @Description 添加动态模板页面请求处理器映射
 * @date 2025/2/21 12:51
 **/
@Component
public class DynamicPageRequestMappingHandlerMapping extends RequestMappingHandlerMapping {

    @Override
    public int getOrder() {
        return -20;
    }

    @Override
    protected void detectHandlerMethods(Object handler) {
    }
}
