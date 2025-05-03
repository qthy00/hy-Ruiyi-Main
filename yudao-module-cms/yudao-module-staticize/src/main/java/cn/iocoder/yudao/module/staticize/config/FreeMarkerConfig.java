package cn.iocoder.yudao.module.staticize.config;

import cn.iocoder.yudao.framework.common.util.io.FileExUtils;
import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.module.staticize.config.properties.FreeMarkerProperties;
import freemarker.cache.*;
import freemarker.template.TemplateException;
import freemarker.template.TemplateExceptionHandler;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.Properties;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/20 00:54
 **/
@Configuration
@EnableConfigurationProperties(FreeMarkerProperties.class)
public class FreeMarkerConfig {
    /**
     * FreeMarker配置类全局唯一，其配置参数可被Template或Environment配置覆盖。
     *
     * <p>
     * 配置生效顺序：Configuration -> Template -> Environment
     * </p>
     *
     * @param properties
     * @param templateLoaders
     * @return
     * @throws TemplateException
     */
    @Bean("staticizeConfiguration")
    @ConditionalOnMissingBean(freemarker.template.Configuration.class)
    freemarker.template.Configuration staticizeFreeMarkerConfiguration(final FreeMarkerProperties properties,
                                                                       final List<TemplateLoader> templateLoaders) throws TemplateException {
        freemarker.template.Configuration cfg = new freemarker.template.Configuration(
                freemarker.template.Configuration.VERSION_2_3_33);
        cfg.setDefaultEncoding(properties.getDefaultEncoding());
        // 模板加载路径
        MultiTemplateLoader multiTemplateLoader = new MultiTemplateLoader(
                templateLoaders.toArray(TemplateLoader[]::new));
        cfg.setTemplateLoader(multiTemplateLoader);
        if (SpringUtils.isProd()) {
            cfg.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
        } else {
            cfg.setTemplateExceptionHandler(TemplateExceptionHandler.HTML_DEBUG_HANDLER);
        }
        // TODO 默认模板缓存策略：Most recently use cache.
        // 缓存分两级，强引用->弱引用，强引用数达到上限则会将使用次数更少的转移到弱引用缓存，强引用不会被JVM释放，弱引用则相反。
        // 默认设置：strongSizeLimit = 100，softSizeLimit = 1000
        //cfg.setCacheStorage(new MruCacheStorage(properties.getMruCache().getStrongSizeLimit(),
        //        properties.getMruCache().getSoftSizeLimit()));
        cfg.setCacheStorage(new freemarker.cache.NullCacheStorage());
        cfg.setNumberFormat("0.##");
        // settings
        if (Objects.nonNull(properties.getSettings()) && !properties.getSettings().isEmpty()) {
            Properties settings = new Properties();
            settings.putAll(properties.getSettings());
            cfg.setSettings(settings);
        }
        return cfg;
    }

    @Bean
    FileTemplateLoader defaultFileTemplateLoader(FreeMarkerProperties properties) throws IOException {
        String templateLoaderPath = properties.getTemplateLoaderPath();
        if (StringUtils.isEmpty(templateLoaderPath)) {
            // 默认取当前项目部署路径同级目录statics作为模板目录
            templateLoaderPath = SpringUtils.getAppParentDirectory() + "/statics/";
        }
        templateLoaderPath = FileExUtils.normalizePath(templateLoaderPath);
        templateLoaderPath = StringUtils.appendIfMissing(templateLoaderPath, "/");
        FileExUtils.mkdirs(templateLoaderPath);
        properties.setTemplateLoaderPath(templateLoaderPath);
        return new FileTemplateLoader(new File(templateLoaderPath));
    }
}
