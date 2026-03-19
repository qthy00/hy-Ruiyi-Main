package cn.iocoder.yudao.module.cms.config.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/17 20:55
 **/
@Getter
@Setter
@ConfigurationProperties(prefix = "qthy.cms")
public class CmsProperties {
    /**
     *	资源文件根目录
     */
    private String resourceRoot;

    /**
     *	资源文件预览根目录
     */
    private String resourcePreview;

    /**
     *	资源文件预览根目录
     */
    private String resourcePreviewHost;

    /**
     * 缓存名统一前缀
     */
    private String cacheName = "cms:";

    /**
     * 系统启动时是否清空cacheName前缀的所有缓存
     */
    private Boolean resetCache = false;


    /**
     * 资源分片文件过期时间，默认：24小时，单位：秒
     */
    private long resourceChunkExpireSeconds = 24 * 60 * 60;

}
