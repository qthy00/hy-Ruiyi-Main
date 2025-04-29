package cn.iocoder.yudao.module.cms.utils;

import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.config.CmsConfig;
import cn.iocoder.yudao.module.cms.dal.dataobject.publishPipe.CmsPublishPipeDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.enums.CmsCoreConstants;
import cn.iocoder.yudao.module.cms.enums.SitePrefixMode;
import cn.iocoder.yudao.module.cms.service.internal.IInternalDataType;
import cn.iocoder.yudao.module.cms.service.internal.impl.InternalDataType_Site;
import cn.iocoder.yudao.module.cms.service.publishPipe.impl.PublishPipeProp_PrefixMode;
import cn.iocoder.yudao.module.system.fixed.BackendContext;
import org.apache.commons.lang3.StringUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/17 20:53
 **/

public class SiteUtils {

    /**
     * 获取站点指定发布通道根目录路径，静态化文件目录
     *
     * @param site 站点
     * @param publishPipeCode 发布通道编码
     * @return 站点发布通道绝对路径
     */
    public static String getSiteRoot(CmsSiteDO site, String publishPipeCode) {
        return CmsConfig.getResourceRoot() + StrUtils.SLASH + getSitePublishPipePath(site.getPath(), publishPipeCode);
    }

    /**
     * 获取站点发布通道访问链接前缀
     */
    public static String getPublishPipePrefix(CmsSiteDO site, String publishPipeCode, boolean isPreview) {
        if (isPreview) {
            return CmsConfig.getResourcePreviewPrefix()
                    + getSitePublishPipePath(site.getPath(), publishPipeCode);
        }
        String pathMode = PublishPipeProp_PrefixMode.getValue(publishPipeCode, site.getPublishPipeProps());
        if (SitePrefixMode.isRelative(pathMode)) {
            return "/";
        }
        return site.getUrl(publishPipeCode);
    }

    /**
     * 站点发布通道相对资源根目录路径 = 站点目录名 + "_" + 发布通道编码 + "/"
     *
     * @param sitePath 站点目录名
     * @param publishPipeCode 发布通道编码
     */
    public static String getSitePublishPipePath(String sitePath, String publishPipeCode) {
        return sitePath + StrUtils.SLASH + sitePath + "_" + publishPipeCode + StrUtils.SLASH;
    }

    /**
     * 获取站点资源文件根目录
     *
     * @param sitePath 站点目录名
     */
    public static String getSiteResourceRoot(String sitePath) {
        return CmsConfig.getResourceRoot() + getSiteResourcePath(sitePath);
    }

    public static String getSiteResourceRoot(CmsSiteDO site) {
        return getSiteResourceRoot(site.getPath());
    }

    public static String getResourcePreviewPrefix(CmsSiteDO site) {
        return CmsConfig.getResourcePreviewPrefix() + getSiteResourcePath(site.getPath());
    }

    /**
     * 获取站点资源文件访问链接前缀
     *
     * @param site 站点
     * @param publishPipeCode 发布通道编码
     * @param isPreview 是否预览模式
     */
    public static String getResourcePrefix(CmsSiteDO site, String publishPipeCode, boolean isPreview) {
        if (isPreview) {
            return getResourcePreviewPrefix(site);
        }
        if (StringUtils.isEmpty(site.getResourceUrl())) {
            return getPublishPipePrefix(site, publishPipeCode, false);
        }
        return site.getResourceUrl();
    }

    /**
     * 获取站点资源相对资源根目录路径
     *
     * @param sitePath 站点目录名
     */
    public static String getSiteResourcePath(String sitePath) {
        return sitePath + StrUtils.SLASH;
    }

    /**
     * 获取站点访问链接
     *
     * @param site 站点
     * @param publishPipeCode 发布通道编码
     * @param isPreview 是否预览模式
     */
    public static String getSiteLink(CmsSiteDO site, String publishPipeCode, boolean isPreview) {
        if (isPreview) {
            String previewPath = IInternalDataType.getPreviewPath(InternalDataType_Site.ID,
                    site.getId(), publishPipeCode);
            return BackendContext.getValue() + previewPath;
        }
        return site.getUrl(publishPipeCode);
    }

    public static String getSiteLinks(CmsSiteDO site, List<CmsPublishPipeDO> pipeList) {
        Map<String, String> urls = new HashMap<>();
        pipeList.forEach(pp -> {
            String url = site.getUrl(pp.getCode());
            if(StringUtils.isNotEmpty(url) && !"/".equals(url)){
                urls.put(pp.getName(), url);
            }
        });

        return urls.entrySet()
                .stream()
                .map(entry -> entry.getKey() + "：" + entry.getValue())
                .collect(Collectors.joining("；"));
    }

    /**
     * 获取模板相对项目资源根目录（ResourceRoot）的路径
     *
     * @param sitePath 站点目录
     * @param publishPipeCode 发布通道编码
     * @param template 模板文件路径，相对于站点模板目录路径
     */
    public static String getTemplateKey(String sitePath, String publishPipeCode, String template) {
        return sitePath + StrUtils.SLASH + sitePath + "_" + publishPipeCode + StrUtils.SLASH + CmsCoreConstants.TEMPLATE_DIRECTORY + template;
    }

    public static String getSiteTemplatePath(String sitePath, String publishPipeCode) {
        return sitePath + StrUtils.SLASH + sitePath + "_" + publishPipeCode + StrUtils.SLASH + CmsCoreConstants.TEMPLATE_DIRECTORY;
    }


    public static String getDomain(String url) {
        if(StrUtils.isEmpty(url)) return null;

        Pattern pattern = Pattern.compile("https?://([^/]+)");
        Matcher matcher = pattern.matcher(url);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }


    public static String readResFile(String path) throws IOException {
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        try (InputStream inputStream = classLoader.getResourceAsStream(path);
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {

            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            return sb.toString();
        }
    }

}
