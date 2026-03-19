package cn.iocoder.yudao.module.cms.dal.dto.resource;

import cn.hutool.extra.spring.SpringUtil;
import cn.iocoder.yudao.module.cms.service.resource.IResourceType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author Lilia
 * @Description
 * @date 2025/11/25 00:30
 **/
@Getter
@Setter
@NoArgsConstructor
public class FileAttribute {

    private IResourceType type;
    private String suffix;
    private String name;
    /**
     * 原始文件网络访问路径
     */
    private String path;
    /**
     * 文件本地存储路径
     */
    private String localPath;
    private String previewPath;
    private boolean isCompressFile = false;
    private String compressFileKey;
    private String filePassword;
    private boolean usePasswordCache;
    private String officePreviewType = SpringUtil.getProperty("office.preview.type");
    private String tifPreviewType;
    private Boolean skipDownLoad = false;
    private Boolean forceUpdatedCache = false;
    private String cacheName;
    private String outFilePath;
    private String cacheListName;
    private boolean isHtmlView = false;

    /**
     * 代理请求到文件服务器的认证请求头，格式如下：
     * {“username”:"test","password":"test"}
     * 请求文件服务器时，会将 json 直接塞到请求头里
     */
    private String hyProxyAuthorization;

    public FileAttribute(String suffix, String name, String path) {
        this.suffix = suffix;
        this.name = name;
        this.path = path;
    }

    public FileAttribute(String suffix, String name, String path, String officePreviewType) {
        this.suffix = suffix;
        this.name = name;
        this.path = path;
        this.officePreviewType = officePreviewType;
    }
}
