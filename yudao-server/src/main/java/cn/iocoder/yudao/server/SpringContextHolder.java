package cn.iocoder.yudao.server;

import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/12 21:51
 **/
@Component
public class SpringContextHolder implements ApplicationContextAware {
    private static ApplicationContext context;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) {
        context = applicationContext;
    }

    public static ApplicationContext getApplicationContext() {
        return context;
    }

    public static void checkBeans() {
        //Map<String, CmsDynamicPageTypeService> beans = context.getBeansOfType(CmsDynamicPageTypeService.class);
        //System.out.println("Spring 中找到的 CmsDynamicPageTypeService 实现类：" + beans.keySet());
        //
        //Map<String, CmsPublishPipeProp> beans2 = context.getBeansOfType(CmsPublishPipeProp.class);
        //System.out.println("Spring 中找到的 CmsPublishPipeProp 实现类：" + beans2.keySet());
    }

}