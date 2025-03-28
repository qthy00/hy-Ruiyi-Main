package cn.iocoder.yudao.framework.common.util.spring;

import cn.hutool.extra.spring.SpringUtil;
import cn.iocoder.yudao.framework.common.util.collection.ArrayUtils;
import cn.iocoder.yudao.framework.common.util.io.FileExUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.aop.framework.AopContext;
import org.springframework.boot.system.ApplicationHome;

import java.io.File;
import java.util.Objects;

/**
 * Spring 工具类
 *
 * @author 芋道源码
 */

public class SpringUtils extends SpringUtil  {

    /**
     * 是否为生产环境
     *
     * @return 是否生产环境
     */
    public static boolean isProd() {
        String activeProfile = getActiveProfile();
        return Objects.equals("prod", activeProfile);
    }


    public static String getAppParentDirectory() {
        ApplicationHome applicationHome = new ApplicationHome(SpringUtils.class);
        File applicationDir = applicationHome.getSource();
        String[] activeProfiles = getActiveProfiles();
        if (ArrayUtils.indexOf("dev", activeProfiles) > -1) {
            String dirPath = FileExUtils.normalizePath(applicationHome.getSource().getAbsolutePath());
            applicationDir = new File(StringUtils.substringBefore(dirPath, "/qthy-common/"));
        }
        String dir = FileExUtils.normalizePath(applicationDir.getParentFile().getAbsolutePath());
        if (dir.contains("/BOOT-INF/lib")) {
            dir = StringUtils.substringBefore(dir, "/BOOT-INF/lib");
        }
        return dir;
    }

    /**
     * 获取aop代理对象
     *
     * @param invoker
     * @return
     */
    @SuppressWarnings("unchecked")
    public static <T> T getAopProxy(T invoker) {
        return (T) AopContext.currentProxy();
    }
}
