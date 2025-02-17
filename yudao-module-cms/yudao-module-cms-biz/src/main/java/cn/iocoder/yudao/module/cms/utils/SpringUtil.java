package cn.iocoder.yudao.module.cms.utils;

import cn.iocoder.yudao.framework.common.util.collection.ArrayUtils;
import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.boot.system.ApplicationHome;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/17 14:52
 **/
@Component
public class SpringUtil implements BeanFactoryPostProcessor, ApplicationContextAware {

    private static ConfigurableListableBeanFactory beanFactory;

    private static ApplicationContext applicationContext;

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
        SpringUtil.beanFactory = beanFactory;
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        SpringUtil.applicationContext = applicationContext;
    }

    public static <T> Map<String, T> getBeanMap(Class<T> clz) {
        return beanFactory.getBeansOfType(clz);
    }

    /**
     * 获取类型为requiredType的对象
     *
     * @param clz
     * @return
     * @throws org.springframework.beans.BeansException
     *
     */
    public static <T> T getBean(Class<T> clz) throws BeansException {
        return beanFactory.getBean(clz);
    }




    /**
     * 获取当前的环境配置，无配置返回null
     *
     * @return 当前的环境配置
     */
    public static String[] getActiveProfiles() {
        return applicationContext.getEnvironment().getActiveProfiles();
    }

    /**
     * 获取应用当前所在目录
     */
    public static String getAppParentDirectory() {
        ApplicationHome applicationHome = new ApplicationHome(SpringUtils.class);
        File applicationDir = applicationHome.getSource();
        String[] activeProfiles = getActiveProfiles();
        if (ArrayUtils.indexOf("dev", activeProfiles) > -1) {
            String dirPath = FileExUtils.normalizePath(applicationHome.getSource().getAbsolutePath());
            applicationDir = new File(StringUtils.substringBefore(dirPath, "/chestnut-common/"));
        }
        String dir = FileExUtils.normalizePath(applicationDir.getParentFile().getAbsolutePath());
        if (dir.contains("/BOOT-INF/lib")) {
            dir = StringUtils.substringBefore(dir, "/BOOT-INF/lib");
        }
        return dir;
    }
}