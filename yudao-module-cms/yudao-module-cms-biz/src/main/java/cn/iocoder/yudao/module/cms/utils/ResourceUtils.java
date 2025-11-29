package cn.iocoder.yudao.module.cms.utils;

import cn.iocoder.yudao.framework.common.util.io.FileExUtils;
import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.property.impl.FileStorageArgsProperty;
import cn.iocoder.yudao.module.cms.service.resource.IResourceType;
import cn.iocoder.yudao.module.cms.service.resource.impl.ResourceType_File;
import cn.iocoder.yudao.module.infra.dal.dataobject.file.FileConfigDO;
import cn.iocoder.yudao.module.infra.framework.file.core.client.db.DBFileClientConfig;
import cn.iocoder.yudao.module.infra.framework.file.core.client.ftp.FtpFileClientConfig;
import cn.iocoder.yudao.module.infra.framework.file.core.client.local.LocalFileClientConfig;
import cn.iocoder.yudao.module.infra.framework.file.core.client.s3.S3FileClientConfig;
import cn.iocoder.yudao.module.infra.framework.file.core.client.sftp.SftpFileClientConfig;
import cn.iocoder.yudao.module.infra.framework.file.core.enums.FileStorageEnum;
import cn.iocoder.yudao.module.infra.service.file.FileConfigService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/28 00:08
 **/
@Slf4j
public class ResourceUtils {

    public static final Pattern ImgHtmlTagPattern = Pattern.compile("<img[^>]+src\\s*=\\s*['\"]([^'\"]+)['\"][^>]*>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL | Pattern.MULTILINE);

    private static final Pattern IUrlTagPattern = Pattern.compile("<[^>]+iurl\\s*=\\s*['\"]([^'\"]+)['\"][^>]*>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL | Pattern.MULTILINE);

    private static final Pattern TagAttrSrcPattern = Pattern.compile("src\\s*=\\s*['\"]([^'\"]+)['\"]",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL | Pattern.MULTILINE);

    private static final Pattern TagAttrHrefPattern = Pattern.compile("href\\s*=\\s*['\"]([^'\"]+)['\"]",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL | Pattern.MULTILINE);

    private static final Pattern TagAttrPosterPattern = Pattern.compile("poster\\s*=\\s*['\"]([^'\"]+)['\"]",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL | Pattern.MULTILINE);

    private static final Pattern TagAttrIUrlPattern = Pattern.compile("iurl\\s*=\\s*['\"]([^'\"]+)['\"]",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL | Pattern.MULTILINE);

    private static final String TEMP_DIRECTORY_RELATIVE_PATH = ".temp/";


    private static final FileConfigService fileConfigService = SpringUtils.getBean(FileConfigService.class);

    public static String getResourceTempDirectory(CmsSiteDO site) {
        return SiteUtils.getSiteResourceRoot(site) + TEMP_DIRECTORY_RELATIVE_PATH;
    }

    /**
     * 通过文件后缀名获取对应资源类型，由于文件资源包含所有文件类型，再获取到超过1个资源类型时将文件资源类型移除再获取。
     */
    public static IResourceType getResourceTypeBySuffix(String suffix) {
        List<IResourceType> list = ContentCoreUtils.getResourceTypes()
                .stream()
                .filter(rt -> rt.check(suffix))
                .toList();
        if (list.size() > 1) {
            for (IResourceType rt : list) {
                if (!ResourceType_File.ID.equals(rt.getId())) {
                    return rt;
                }
            }
        }
        return list.get(0);
    }

    public static String getResourcePrefix(String storageType, CmsSiteDO site, String publishPipeCode, boolean isPreview) {
        if ("Local".equals(storageType)) {
            return SiteUtils.getResourcePrefix(site, publishPipeCode, isPreview);
        }
        FileStorageArgsProperty.FileStorageArgs fileStorageArgs = FileStorageArgsProperty.getValue(site.getConfigProps());
        if (fileStorageArgs != null && StringUtils.isNotEmpty(fileStorageArgs.getDomain())) {
            return StringUtils.appendIfMissing(fileStorageArgs.getDomain(), "/");
        }
        // 无法获取到对象存储访问地址时默认使用站点资源域名
        return site.getResourceUrl();
    }

    /**
     * 处理html中包含iurl属性的标签，移除iurl属性，如果标签中包含src或者href属性则替换成iurl属性值
     */
    public static String dealHtmlInternalUrl(String content) {
        if (StringUtils.isBlank(content)) {
            return content;
        }
        Matcher matcher = IUrlTagPattern.matcher(content);
        int lastEndIndex = 0;
        StringBuilder sb = new StringBuilder();
        while (matcher.find(lastEndIndex)) {
            int s = matcher.start();
            sb.append(content, lastEndIndex, s);

            String tagStr = matcher.group();
            String iurl = matcher.group(1);
            // begin
            try {
                // 移除iurl属性
                tagStr = TagAttrIUrlPattern.matcher(tagStr).replaceAll("");
                tagStr = matchAttrForIUrl(tagStr, iurl);
            } catch (Exception e) {
                log.warn("InternalUrl parse failed: " + iurl, e);
            }
            // end
            sb.append(tagStr.replace("\\s+", " "));

            lastEndIndex = matcher.end();
        }
        sb.append(content.substring(lastEndIndex));
        return sb.toString();
    }

    private static String matchAttrForIUrl(String tagStr, String iurl) {
        if (tagStr.startsWith("<video ")) {
            Matcher matcherPoster = TagAttrPosterPattern.matcher(tagStr);
            if (matcherPoster.find()) {
                tagStr = tagStr.substring(0, matcherPoster.start()) + "poster=\"" + iurl + "\""
                        + tagStr.substring(matcherPoster.end());
            }
        } else if(tagStr.startsWith("<a ")) {
            Matcher matcherHref = TagAttrHrefPattern.matcher(tagStr);
            if (matcherHref.find()) {
                tagStr = tagStr.substring(0, matcherHref.start()) + "href=\"" + iurl + "\""
                        + tagStr.substring(matcherHref.end());
            }
        } else {
            Matcher matcherSrc = TagAttrSrcPattern.matcher(tagStr);
            if (matcherSrc.find()) {
                tagStr = tagStr.substring(0, matcherSrc.start()) + "src=\"" + iurl + "\""
                        + tagStr.substring(matcherSrc.end());
            }
        }
        return tagStr;
    }

    public static Map<String, String> getDomainPath(Long configId) {
        FileConfigDO fileConfig = fileConfigService.getFileConfig(configId);
        FileStorageEnum storage = FileStorageEnum.getByStorage(fileConfig.getStorage());

        if (storage.getConfigClass() == LocalFileClientConfig.class) {
            LocalFileClientConfig config = (LocalFileClientConfig) fileConfig.getConfig();
            return Map.of("domain", config.getDomain(), "basePath", config.getBasePath());
        } else if (storage.getConfigClass() == DBFileClientConfig.class){
            DBFileClientConfig config = (DBFileClientConfig) fileConfig.getConfig();
            return Map.of("domain", config.getDomain());
        } else if (storage.getConfigClass() == FtpFileClientConfig.class){
            FtpFileClientConfig config = (FtpFileClientConfig) fileConfig.getConfig();
            return Map.of("domain", config.getDomain(), "basePath", config.getBasePath());
        } else if (storage.getConfigClass() == S3FileClientConfig.class){
            S3FileClientConfig config = (S3FileClientConfig) fileConfig.getConfig();
            return Map.of("domain", config.getDomain());
        } else if (storage.getConfigClass() == SftpFileClientConfig.class){
            SftpFileClientConfig config = (SftpFileClientConfig) fileConfig.getConfig();
            return Map.of("domain", config.getDomain(), "basePath", config.getBasePath());
        }
        return new HashMap<>();
    }

    public static String resolveStoragePath(String resourcePath, Long configId) {
        Map<String, String> map = getDomainPath(configId);
        if (map.isEmpty()) {
            return resourcePath;
        }
        if (map.containsKey("domain") && map.containsKey("basePath")) {
            return resourcePath.replace(map.get("domain"), map.get("basePath"));
        }
        return resourcePath;
    }


    public static File createTempFile(CmsSiteDO site, String resourcePath) {
        String tempDirectory = ResourceUtils.getResourceTempDirectory(site);
        File tempFile = new File(tempDirectory + resourcePath);
        FileExUtils.mkdirs(tempFile.getParent());
        tempFile.deleteOnExit(); // 万一异常也自动清除
        return tempFile;
    }
}
