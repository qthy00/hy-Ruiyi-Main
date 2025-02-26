package cn.iocoder.yudao.module.cms.config;

import cn.iocoder.yudao.module.cms.config.properties.CmsProperties;
import cn.iocoder.yudao.module.cms.config.properties.CmsPublishProperties;
import cn.iocoder.yudao.module.cms.enums.CmsCoreConstants;
import cn.iocoder.yudao.module.cms.publish.CmsStaticizeService;
import cn.iocoder.yudao.module.cms.publish.IPublishStrategy;
import cn.iocoder.yudao.module.cms.publish.strategies.ThreadPoolPublishStrategy;
import cn.iocoder.yudao.module.cms.utils.FileExUtils;
import cn.iocoder.yudao.module.cms.utils.SpringUtil;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.ap.shaded.freemarker.cache.FileTemplateLoader;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;
import java.io.IOException;
import java.util.Collection;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/17 20:54
 **/
@Slf4j
@Configuration
@EnableConfigurationProperties({ CmsProperties.class, CmsPublishProperties.class })
public class CmsConfig implements WebMvcConfigurer {

    private static String CACHE_PREFIX;

    private static String RESOURCE_ROOT;

    private static String BACKEND_URL;

    //private final RedisCache redisCache;

    private final CmsProperties properties;

    public CmsConfig(CmsProperties properties) {
        // CMS缓存前缀
        CACHE_PREFIX = properties.getCacheName();
        BACKEND_URL = properties.getBackendUrl();
        // 站点资源存放根目录
        RESOURCE_ROOT = properties.getResourceRoot();
        if (StringUtils.isEmpty(RESOURCE_ROOT)) {
            RESOURCE_ROOT = SpringUtil.getAppParentDirectory() + "/wwwroot_release/";
        }
        RESOURCE_ROOT = StringUtils.appendIfMissing(FileExUtils.normalizePath(RESOURCE_ROOT), "/");
        FileExUtils.mkdirs(RESOURCE_ROOT);
        properties.setResourceRoot(RESOURCE_ROOT);
        log.info("ResourceRoot: {}", RESOURCE_ROOT);

        this.properties = properties;
        //this.redisCache = redisCache;
    }

    @Bean
    public FileTemplateLoader cmsFileTemplateLoader() throws IOException {
        return new FileTemplateLoader(new File(RESOURCE_ROOT));
    }

    public String getCachePrefix() {
        return CACHE_PREFIX;
    }

    /**
     * 获取本地资源存储根目录
     * <p>
     * 如果未配置，开发环境取项目根目录下wwwroot_release，部署环境取项目部署同级目录wwwroot_release
     * </p>
     */
    public static String getResourceRoot() {
        return RESOURCE_ROOT;
    }

    public static String getResourcePreviewPrefix() {
        //后台访问地址+预览地址
        return BACKEND_URL + CmsCoreConstants.RESOURCE_PREVIEW_PREFIX;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        /** 本地文件上传路径 */
        registry.addResourceHandler(CmsCoreConstants.RESOURCE_PREVIEW_PREFIX + "**")
                .addResourceLocations("file:" + getResourceRoot());
    }

    //@PostConstruct
    //public void resetCache() {
    //    if (this.properties.getResetCache()) {
    //        Collection<String> keys = this.redisCache.keys(this.properties.getCacheName() + "*");
    //        this.redisCache.deleteObjects(keys);
    //        log.info("Clear redis caches with prefix `{}`", this.properties.getCacheName());
    //    }
    //}

    @Bean
    @ConditionalOnMissingBean(IPublishStrategy.class)
    public IPublishStrategy publishStrategy(CmsPublishProperties publishProperties, CmsStaticizeService cmsStaticizeService) {
        return new ThreadPoolPublishStrategy(publishProperties, cmsStaticizeService);
    }
}
