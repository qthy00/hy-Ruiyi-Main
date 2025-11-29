package cn.iocoder.yudao.module.cms.utils;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.math.NumberUtils;


import java.io.File;
import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.CMS_INVALID_PROPERTY;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/16 19:18
 **/
public class ConfigPropertyUtils {

    private static final String MAIN_DIRECTORY_NAME = "yudao-server";

    /**
     * 敏感数据替换占位符
     */
    public static final String SensitivePlaceholder = "******";

    private static final Map<String, CmsPropertyService> ConfigProperties = SpringUtils.getBeansOfType(CmsPropertyService.class);

    /**
     * 获取配置属性声明类
     *
     * @param propertyKey
     * @return
     */
    public static CmsPropertyService getConfigProperty(String propertyKey) {
        return ConfigProperties.get(CmsPropertyService.BEAN_NAME_PREFIX + propertyKey);
    }

    /**
     * 获取指定使用场景的配置属性声明类列表
     *
     * @param useType
     * @return
     */
    public static List<CmsPropertyService> getConfigPropertiesByUseType(CmsPropertyService.UseType useType) {
        return ConfigProperties.values().stream().filter(p -> p.checkUseType(useType)).collect(Collectors.toList());
    }

    public static Map<String, Object> parseConfigProps(Map<String, String> configProps, CmsPropertyService.UseType useType) {
        Map<String, Object> map = new HashMap<>();
        List<CmsPropertyService> props = ConfigPropertyUtils.getConfigPropertiesByUseType(useType);
        for (CmsPropertyService prop : props) {
            map.put(prop.getId(), prop.getPropValue(configProps));
            if (prop.isSensitive() && StrUtil.isNotEmpty(configProps.get(prop.getId()))) {
                map.put(prop.getId(), SensitivePlaceholder);
            }
        }
        return map;
    }

    /**
     * 过滤掉map中不符合条件的key-value.
     *
     * @param configProps
     * @param useType
     */
    public static void filterConfigProps(Map<String, String> configProps, Map<String, String> oldConfigProps, CmsPropertyService.UseType useType) {
        for (Iterator<Map.Entry<String, String>> iterator = configProps.entrySet().iterator(); iterator.hasNext();) {
            Map.Entry<String, String> e = iterator.next();
            CmsPropertyService property = getConfigProperty(e.getKey());
            if (property == null || !property.checkUseType(useType)) {
                iterator.remove();
                continue;
            }
            if (!property.validate(e.getValue())) {
                throw exception(CMS_INVALID_PROPERTY, property.getId(), e.getValue());
            }
            if (property.isSensitive() && SensitivePlaceholder.equals(e.getValue())) {
                e.setValue(oldConfigProps.get(e.getKey())); // 敏感数据未改变
            }
        }
    }

    /**
     * 获取字符串类型配置属性值
     *
     * @param propertyKey
     * @param props
     * @return
     */
    public static String getStringValue(String propertyKey, Map<String, String> props) {
        return getStringValue(propertyKey, props, null);
    }

    /**
     * 获取字符串类型配置属性值，优先firstProps，firstProps没有则查找secondProps
     *
     * @param propertyKey
     * @param firstProps
     * @param secondProps
     * @return
     */
    public static String getStringValue(String propertyKey, Map<String, String> firstProps,
                                        Map<String, String> secondProps) {
        CmsPropertyService prop = getConfigProperty(propertyKey);
        String v = null;
        if (prop != null) {
            v = MapUtils.getString(firstProps, prop.getId());
            if (StrUtil.isEmpty(v)) {
                v = MapUtils.getString(secondProps, prop.getId());
            }
        }
        return v;
    }

    /**
     * 获取整数类型配置属性值
     *
     * @param propertyKey
     * @param props
     * @return
     */
    public static int getIntValue(String propertyKey, Map<String, String> props) {
        return getIntValue(propertyKey, props, null);
    }

    /**
     * 获取整数类型配置属性值，优先firstProps，firstProps没有则查找secondProps
     *
     * @param propertyKey
     * @param firstProps
     * @param secondProps
     * @return
     */
    public static int getIntValue(String propertyKey, Map<String, String> firstProps, Map<String, String> secondProps) {
        CmsPropertyService prop = getConfigProperty(propertyKey);
        int intV = 0;
        if (prop != null) {
            String v = MapUtils.getString(firstProps, prop.getId());
            if (NumberUtils.isCreatable(v)) {
                intV = NumberUtils.toInt(v);
            } else {
                v = MapUtils.getString(secondProps, prop.getId());
                if (NumberUtils.isCreatable(v)) {
                    intV = NumberUtils.toInt(v);
                }
            }
        }
        return intV;
    }


    public static String getHomePath() {
        String userDir = System.getenv("HYSAAS_BIN_FOLDER");
        if (userDir == null) {
            userDir = System.getProperty("user.dir");
        }
        if (userDir.endsWith("bin")) {
            userDir = userDir.substring(0, userDir.length() - 4);
        } else {
            String separator = File.separator;
            if (userDir.endsWith(MAIN_DIRECTORY_NAME)) {
                userDir = userDir + separator + "src" + separator +  "main";
            } else {
                userDir = userDir + separator + MAIN_DIRECTORY_NAME + separator + "src" + separator + "main";
            }
        }
        return userDir;
    }

    // 获取环境变量，如果找不到则返回默认值
    @SuppressWarnings("SameParameterValue")
    private static String getEnvOrDefault(String key, String def) {
        String value = System.getenv(key);
        return value == null ? def : value;
    }

    // 返回参数列表中第一个真实存在的路径，或者 null
    private static String firstExists(File... paths) {
        for (File path : paths) {
            if (path.exists()) {
                return path.getAbsolutePath();
            }
        }
        return null;
    }

    public static String getUserDir() {
        String userDir = System.getProperty("user.dir");
        String binFolder = getEnvOrDefault("HYSAAS_BIN_FOLDER", userDir);

        File pluginPath = new File(binFolder);

        // 如果指定了 bin 或其父目录，则返回父目录
        if (new File(pluginPath, "bin").exists()) {
            return pluginPath.getAbsolutePath();

        } else if (pluginPath.exists() && pluginPath.getName().equals("bin")) {
            return pluginPath.getParentFile().getAbsolutePath();

        } else {
            return firstExists(new File(pluginPath, MAIN_DIRECTORY_NAME),
                    new File(pluginPath.getParentFile(), MAIN_DIRECTORY_NAME));
        }
    }

}
