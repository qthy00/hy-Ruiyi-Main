package cn.iocoder.yudao.module.cms.service.core.impl;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.article.CmsArticleDO;
import cn.iocoder.yudao.module.cms.service.content.IArticleBodyFormat;
import cn.iocoder.yudao.module.cms.service.content.article.CmsArticleService;
import cn.iocoder.yudao.module.cms.service.content.impl.ArticleBodyFormat_RichText;
import cn.iocoder.yudao.module.cms.service.core.ICoreDataHandler;
import cn.iocoder.yudao.module.cms.service.site.impl.SiteExportContext;
import cn.iocoder.yudao.module.cms.service.site.impl.SiteImportContext;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;

/**
 * @author Lilia
 * @Description 文章内容核心数据处理器
 * @date 2025/3/14 01:14
 **/
@Slf4j
@Component
@RequiredArgsConstructor
public class ArticleCoreDataHandler implements ICoreDataHandler {

    private final CmsArticleService articleService;

    private final Map<String, IArticleBodyFormat> articleBodyFormatMap;

    @Override
    public void onSiteExport(SiteExportContext context) {
        // cms_article_detail
        AsyncTaskManager.setTaskTenPercentProgressInfo("正在导出文章详情数据");
        long offset = 0;
        int pageSize = 200;
        int fileIndex = 1;
        while (true) {
            LambdaQueryWrapper<CmsArticleDO> q = new LambdaQueryWrapper<CmsArticleDO>()
                    .eq(CmsArticleDO::getSiteId, context.getSite().getId())
                    .gt(CmsArticleDO::getContentId, offset)
                    .orderByAsc(CmsArticleDO::getContentId);
            Page<CmsArticleDO> page = articleService.dao().page(new Page<>(1, pageSize, false), q);
            if (!page.getRecords().isEmpty()) {
                context.saveData(CmsArticleDO.TABLE_NAME, JsonUtils.toJsonString(page.getRecords()), fileIndex);
                if (page.getRecords().size() < pageSize) {
                    break;
                }
                offset = page.getRecords().get(page.getRecords().size() - 1).getContentId();
                fileIndex++;
            } else {
                break;
            }
        }
    }

    @Override
    public void onSiteImport(SiteImportContext context) {
        AsyncTaskManager.setTaskTenPercentProgressInfo("正在导入文章详情数据");
        // cms_article_detail
        List<File> files = context.readDataFiles(CmsArticleDO.TABLE_NAME);
        files.forEach(file -> {
            List<CmsArticleDO> list = JsonUtils.parseArray(file, CmsArticleDO.class);
            for (CmsArticleDO data : list) {
                Long oldContentId = data.getContentId();
                try {
                    Long contentId = context.getContentIdMap().get(oldContentId);
                    data.setContentId(contentId);
                    data.setSiteId(context.getSite().getId());
                    String contentHtml = data.getContentHtml();
                    // 替换正文内部资源地址
                    StringBuilder html = new StringBuilder();
                    int index = 0;
                    Matcher matcher = InternalUrlUtils.InternalUrlTagPattern.matcher(data.getContentHtml());
                    while (matcher.find()) {
                        String tagStr = matcher.group();
                        String iurl = matcher.group(1);
                        String newIurl = context.dealInternalUrl(iurl);
                        tagStr = StrUtils.replaceEx(tagStr, iurl, newIurl);
                        html.append(contentHtml, index, matcher.start()).append(tagStr);
                        index = matcher.end();
                    }
                    html.append(contentHtml.substring(index));
                    data.setContentHtml(html.toString());
                    if (!articleBodyFormatMap.containsKey(IArticleBodyFormat.BEAN_PREFIX + data.getFormat())) {
                        data.setFormat(ArticleBodyFormat_RichText.ID); // 不支持的文章格式一律设置为富文本格式
                    }
                    articleService.dao().save(data);
                } catch (Exception e) {
                    AsyncTaskManager.addErrMessage("导入文章数据`" + oldContentId + "`失败：" + e.getMessage());
                    log.error("Import article detail failed: {}", oldContentId, e);
                }
            }
        });

    }
}
