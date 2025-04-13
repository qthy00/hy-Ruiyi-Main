package cn.iocoder.yudao.module.cms.service.resource.impl;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.article.CmsArticleDO;
import cn.iocoder.yudao.module.cms.service.content.article.CmsArticleService;
import cn.iocoder.yudao.module.cms.service.content.impl.ArticleBodyFormat_RichText;
import cn.iocoder.yudao.module.cms.service.internal.InternalURL;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceStat;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;


/**
 * @author Lilia
 * @Description 文章正文资源引用统计
 * @date 2025/4/12 05:42 
 **/
@Slf4j
@RequiredArgsConstructor
@Component(CmsResourceStat.BEAN_PREFIX + ArticleRichTextResourceStat.TYPE)
public class ArticleRichTextResourceStat implements CmsResourceStat {

    public static final String TYPE = "ArticleRichText";

    private final CmsArticleService articleService;

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public void statQuotedResource(Long siteId, Map<Long, Long> quotedResources) throws InterruptedException {
        int pageSize = 100;
        long lastId = 0L;
        int count = 0;
        long total = articleService.dao().lambdaQuery().select(List.of(CmsArticleDO::getContentId))
                .eq(CmsArticleDO::getSiteId, siteId)
                .eq(CmsArticleDO::getFormat, ArticleBodyFormat_RichText.ID)
                .count();
        while (true) {
            LambdaQueryWrapper<CmsArticleDO> q = new LambdaQueryWrapper<CmsArticleDO>()
                    .select(List.of(CmsArticleDO::getContentHtml))
                    .eq(CmsArticleDO::getSiteId, siteId)
                    .eq(CmsArticleDO::getFormat, ArticleBodyFormat_RichText.ID)
                    .gt(CmsArticleDO::getContentId, lastId)
                    .orderByAsc(CmsArticleDO::getContentId);
            Page<CmsArticleDO> page = articleService.dao().page(new Page<>(0, pageSize, false), q);
            for (CmsArticleDO articleDetail : page.getRecords()) {
                AsyncTaskManager.setTaskProgressInfo((int) (count * 100 / total),
                        "正在统计富文本文章正文资源引用：" + count + " / " + total + "]");
                lastId = articleDetail.getContentId();
                // 解析文章正文
                Matcher matcher = InternalUrlUtils.InternalUrlTagPattern.matcher(articleDetail.getContentHtml());
                while (matcher.find()) {
                    String iurl = matcher.group(1);
                    try {
                        InternalURL internalUrl = InternalUrlUtils.parseInternalUrl(iurl);
                        if (Objects.nonNull(internalUrl)) {
                            quotedResources.compute(internalUrl.getId(), (k, v) -> Objects.isNull(v) ? 1 : v + 1);
                        }
                    } catch (Exception e) {
                        log.warn("InternalUrl parse failed: {}", iurl, e);
                    }
                }
                AsyncTaskManager.checkInterrupt();
                count++;
            }
            if (page.getRecords().size() < pageSize) {
                break;
            }
        }
    }
}
