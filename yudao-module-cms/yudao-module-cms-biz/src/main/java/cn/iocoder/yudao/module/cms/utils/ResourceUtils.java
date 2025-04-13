package cn.iocoder.yudao.module.cms.utils;

import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.property.impl.FileStorageArgsProperty;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceType;
import cn.iocoder.yudao.module.cms.service.resource.impl.CmsResourceType_File;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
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

    public static String getResourceTempDirectory(CmsSiteDO site) {
        return SiteUtils.getSiteResourceRoot(site) + TEMP_DIRECTORY_RELATIVE_PATH;
    }

    /**
     * 通过文件后缀名获取对应资源类型，由于文件资源包含所有文件类型，再获取到超过1个资源类型时将文件资源类型移除再获取。
     */
    public static CmsResourceType getResourceTypeBySuffix(String suffix) {
        List<CmsResourceType> list = ContentCoreUtils.getResourceTypes().stream().filter(rt -> rt.check(suffix)).toList();
        if (list.size() > 1) {
            for (CmsResourceType rt : list) {
                if (!CmsResourceType_File.ID.equals(rt.getId())) {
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
}
