package cn.iocoder.yudao.module.cms.config;

import cn.iocoder.yudao.module.cms.config.properties.CmsProperties;
import cn.iocoder.yudao.module.cms.config.properties.CmsPublishProperties;
import cn.iocoder.yudao.module.cms.enums.CmsCoreConstants;
import cn.iocoder.yudao.module.cms.service.publish.CmsStaticizeService;
import cn.iocoder.yudao.module.cms.publish.IPublishStrategy;
import cn.iocoder.yudao.module.cms.publish.strategies.ThreadPoolPublishStrategy;
import cn.iocoder.yudao.framework.common.util.io.FileExUtils;
import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.module.system.fixed.BackendContext;
import freemarker.cache.FileTemplateLoader;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;
import java.io.IOException;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/17 20:54
 **/
@Slf4j
@Configuration
@EnableConfigurationProperties({ CmsProperties.class, CmsPublishProperties.class })
public class CmsConfig implements WebMvcConfigurer {

    public static final String BEAN_NAME = "cmsConfig";

    private static String CACHE_PREFIX = "cms:";

    private static String RESOURCE_ROOT;

    private static String RESOURCE_PREVIEW;


    private final CmsProperties properties;

    public CmsConfig(CmsProperties properties) {
        // CMS缓存前缀
        CACHE_PREFIX = properties.getCacheName();
        // 站点资源存放根目录
        RESOURCE_ROOT = properties.getResourceRoot();
        if (StringUtils.isEmpty(RESOURCE_ROOT)) {
            RESOURCE_ROOT = SpringUtils.getAppParentDirectory() + "/wwwroot_release/";
        }
        RESOURCE_ROOT = StringUtils.appendIfMissing(FileExUtils.normalizePath(RESOURCE_ROOT), "/");
        FileExUtils.mkdirs(RESOURCE_ROOT);
        properties.setResourceRoot(RESOURCE_ROOT);
        log.info("ResourceRoot: {}", RESOURCE_ROOT);

        RESOURCE_PREVIEW = properties.getResourcePreview();
        if (StringUtils.isEmpty(RESOURCE_PREVIEW)) {
            RESOURCE_PREVIEW = SpringUtils.getAppParentDirectory() + "/wwwroot_release/preview/";
        }
        RESOURCE_PREVIEW = StringUtils.appendIfMissing(FileExUtils.normalizePath(RESOURCE_PREVIEW), "/");
        properties.setResourcePreview(RESOURCE_PREVIEW);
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
    public static String getResourcePreview() {
        return RESOURCE_PREVIEW;
    }



    public static String getResourcePreviewPrefix() {
        //后台访问地址+预览地址
        return BackendContext.getValue() + CmsCoreConstants.RESOURCE_PREVIEW_PREFIX;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        /** 本地文件上传路径 */
        registry.addResourceHandler("/admin-api/"+CmsCoreConstants.RESOURCE_PREVIEW_PREFIX + "**")
                .addResourceLocations(getFileResourcePath())
                .setCachePeriod(0)
                .resourceChain(true);
    }

    private String getFileResourcePath() {
        String path = getResourceRoot();
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            return "file:///" + path.replace("\\", "/"); // Windows 需要 3 个斜杠
        } else {
            return "file://" + path; // Linux/macOS 需要 2 个斜杠
        }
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
    public IPublishStrategy publishStrategy(CmsPublishProperties publishProperties, @Lazy CmsStaticizeService staticizeService) {
        return new ThreadPoolPublishStrategy(publishProperties, staticizeService);
    }
}
