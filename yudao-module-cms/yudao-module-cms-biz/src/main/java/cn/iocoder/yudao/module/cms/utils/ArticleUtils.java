package cn.iocoder.yudao.module.cms.utils;

import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsPageWidgetDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import cn.iocoder.yudao.module.cms.service.advertisement.CmsPageWidgetService;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.internal.IInternalDataType;
import cn.iocoder.yudao.module.cms.service.internal.impl.InternalDataType_PageWidget;
import cn.iocoder.yudao.module.cms.service.property.impl.EnableSSIProperty;
import cn.iocoder.yudao.module.cms.service.publish.CmsPublishService;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.template.impl.tag.CmsIncludeTag;
import org.apache.commons.lang3.StringUtils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/5 00:11
 **/
public class ArticleUtils {
    private static final CmsSiteService siteService = SpringUtils.getBean(CmsSiteService.class);

    private static final CmsColumnService catalogService = SpringUtils.getBean(CmsColumnService.class);

    private static final CmsContentService contentService = SpringUtils.getBean(CmsContentService.class);

    private static final CmsPageWidgetService pageWidgetService = SpringUtils.getBean(CmsPageWidgetService.class);

    private static final CmsPublishService publishService = SpringUtils.getBean(CmsPublishService.class);


    /**
     * 内容扩展模板内容占位符标签匹配
     */
    public static final Pattern ContentExPlaceholderTagPattern = Pattern.compile("<img[^>]+ex_cid\\s*=\\s*['\"]([^'\"]+)['\"][^>]*>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL | Pattern.MULTILINE);

    /**
     * 替换文章正文内容扩展模板占位符，需要在处理图片链接前处理
     * <p>
     * 占位符：<img src="/UEditorPlus/themes/default/images/spacer.gif" ex_cid="{content.id}" title="{content.title}" class="img_group_placeholder" />
     * 替换为ssi引用标签
     * </p>
     */
    public static String dealContentEx(String articleBody, long catalogId, String publishPipeCode, boolean isPreview) {
        if (StringUtils.isBlank(articleBody)) {
            return articleBody;
        }
        Matcher matcher = ContentExPlaceholderTagPattern.matcher(articleBody);
        int lastEndIndex = 0;
        StringBuilder sb = new StringBuilder();
        while (matcher.find(lastEndIndex)) {
            int s = matcher.start();
            sb.append(articleBody, lastEndIndex, s);

            String placeholderImgTag = matcher.group();
            String contentId = matcher.group(1);
            try {
                CmsContentDO _content = contentService.dao().getById(contentId);
                if (_content != null) {
                    CmsSiteDO site = siteService.getSite(_content.getSiteId());
                    CmsColumnDO catalog = catalogService.getCatalog(catalogId);
                    if (isPreview) {
                        // 获取预览内容
                        placeholderImgTag = publishService.getContentExPageData(_content, publishPipeCode, true);
                    } else {
                        boolean ssiEnabled = EnableSSIProperty.getValue(site.getConfigProps());
                        if (catalog.isStaticize() && ssiEnabled) {
                            String staticFilePath = ContentUtils.getContentExPath(site, catalog, _content, publishPipeCode);
                            placeholderImgTag = StrUtils.messageFormat(CmsIncludeTag.SSI_INCLUDE_TAG, "/" + staticFilePath);
                        } else {
                            // 获取浏览内容
                            placeholderImgTag = publishService.getContentExPageData(_content, publishPipeCode, false);
                        }
                    }
                } else {
                    placeholderImgTag = StringUtils.EMPTY;
                }
            } catch (Exception e1) {
                AsyncTaskManager.addErrMessage("Replace content-ex placeholder failed: " + contentId);
            }
            sb.append(placeholderImgTag);
            lastEndIndex = matcher.end();
        }
        sb.append(articleBody.substring(lastEndIndex));
        return sb.toString();
    }

    /**
     * 页面部件占位符标签匹配
     */
    public static final Pattern PageWidgetImgHtmlTagPattern = Pattern.compile("<img[^>]+pw_code\\s*=\\s*['\"]([^'\"]+)['\"][^>]*>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL | Pattern.MULTILINE);

    /**
     * 替换文章正文页面部件占位符，需要在处理图片链接前处理
     * <p>
     * 占位符：<img src="/UEditorPlus/themes/default/images/spacer.gif" pw_code="{pageWidget.code}" title="{pageWidget.name}" class="pw_placeholder" />
     * 替换为ssi引用标签
     * </p>
     */
    public static String dealPageWidget(CmsContentDO content, String articleBody, boolean isPreview) {
        if (StringUtils.isBlank(articleBody)) {
            return articleBody;
        }
        //CmsSiteDO site = siteService.getSite(content.getSiteId());
        //CmsColumnDO catalog = catalogService.getCatalog(content.getCatalogId());
        //Matcher matcher = PageWidgetImgHtmlTagPattern.matcher(articleBody);
        //int lastEndIndex = 0;
        StringBuilder sb = new StringBuilder();
        //while (matcher.find(lastEndIndex)) {
        //    int s = matcher.start();
        //    sb.append(articleBody, lastEndIndex, s);
        //
        //    String placeholderImgTag = matcher.group();
        //    String pageWidgetCode = matcher.group(1);
        //    try {
        //        CmsPageWidgetDO pw = pageWidgetService.getPageWidget(site.getId(), pageWidgetCode);
        //        if (pw != null) {
        //            if (isPreview) {
        //                IInternalDataType internalDataType = ContentCoreUtils.getInternalDataType(InternalDataType_PageWidget.ID);
        //                placeholderImgTag = internalDataType.getPageData(new IInternalDataType.RequestData(pw.getId(),
        //                        1, pw.getPublishPipeCode(), true, null));
        //            } else {
        //                boolean ssiEnabled = EnableSSIProperty.getValue(site.getConfigProps());
        //                if (catalog.isStaticize() && ssiEnabled) {
        //                    String staticFileName = PageWidgetUtils.getStaticFileName(pw, site.getStaticSuffix(pw.getPublishPipeCode()));
        //                    String staticFilePath = pw.getPath() + staticFileName;
        //                    placeholderImgTag = StrUtils.messageFormat(CmsIncludeTag.SSI_INCLUDE_TAG, "/" + staticFilePath);
        //                } else {
        //                    IInternalDataType internalDataType = ContentCoreUtils.getInternalDataType(InternalDataType_PageWidget.ID);
        //                    placeholderImgTag = internalDataType.getPageData(new IInternalDataType.RequestData(pw.getId(),
        //                            1, pw.getPublishPipeCode(), false, null));
        //                }
        //            }
        //        }
        //    } catch (Exception e1) {
        //        AsyncTaskManager.addErrMessage("Replace page widget placeholder failed: " + pageWidgetCode);
        //    }
        //    sb.append(placeholderImgTag);
        //    lastEndIndex = matcher.end();
        //}
        //sb.append(articleBody.substring(lastEndIndex));
        return sb.toString();
    }
}
