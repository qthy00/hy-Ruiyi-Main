package cn.iocoder.yudao.module.cms.service.words;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.article.CmsArticleDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsHotWordDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsHotWordGroupDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsTagWordDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsTagWordGroupDO;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.cms.mq.message.ContentSendMessage;
import cn.iocoder.yudao.module.cms.service.content.IContent;
import cn.iocoder.yudao.module.cms.service.content.impl.ArticleContentType;
import cn.iocoder.yudao.module.cms.service.property.impl.HotWordGroupsProperty;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 06:41
 **/
@Slf4j
@Component
@RequiredArgsConstructor
public class WordEventService {
    private final CmsSensitiveWordService sensitiveWordService;

    private final CmsHotWordService hotWordService;

    private final CmsHotWordGroupService hotWordGroupService;

    private final CmsTagWordService tagWordService;

    private final CmsTagWordGroupService tagWordGroupService;

    private final CmsErrorProneWordService errorProneWordService;

    private final CmsSiteService siteService;

    public void beforeContentSave(ContentSendMessage message) {
        IContent<?> content = message.getContent();
        if (ArticleContentType.ID.equals(content.getContentType()) && !content.getContentEntity().isLinkContent()
                && !ContentCopyType.isMapping(content.getContentEntity().getCopyType())) {
            CmsArticleDO articleDetail = (CmsArticleDO) content.getExtendEntity();
            String contentHtml = articleDetail.getContentHtml();
            // 敏感词处理
            contentHtml = sensitiveWordService.replaceSensitiveWords(contentHtml, null);
            // 易错词处理
            contentHtml = errorProneWordService.replaceErrorProneWords(contentHtml);
            // 热词处理
            CmsSiteDO site = siteService.getSite(content.getSiteId());
            String[] groupCodes = HotWordGroupsProperty.getHotWordGroupCodes(message.getCatalog().getConfigProps(), site.getConfigProps());
            if (Objects.nonNull(groupCodes) && groupCodes.length > 0) {
                contentHtml = hotWordService.replaceHotWords(contentHtml, site.getId().toString(), groupCodes, null, null);
            }
            articleDetail.setContentHtml(contentHtml);
        }
    }

    public void beforeSiteDelete(CmsSiteDO site) {
        Long siteId = site.getId();
        long pageSize = 500;
        long total = 0;
        try {
            // 删除热词分组数据
            total = this.hotWordGroupService.selectCountByOwner(siteId);
            for (int i = 0; i * pageSize < total; i++) {
                AsyncTaskManager.setTaskProgressInfo((int) (i * pageSize * 100 / total),
                        "正在删热词分组数据：" + (i * pageSize) + "/" + total);
                LambdaQueryWrapper<CmsHotWordGroupDO> wrapper = new LambdaQueryWrapper<CmsHotWordGroupDO>()
                        .eq(CmsHotWordGroupDO::getOwner, siteId)
                        .last("limit " + pageSize);
                this.hotWordGroupService.deleteByQuery(wrapper);
            }
        } catch (Exception e) {
            AsyncTaskManager.addErrMessage("删除热词分组数据错误：" + e.getMessage());
            log.error("Delete hot word group failed on site[{}] delete", siteId);
        }
        try {
            // 删除热词数据
            total = this.hotWordService.selectCountByOwner(siteId);
            for (int i = 0; i * pageSize < total; i++) {
                AsyncTaskManager.setTaskProgressInfo((int) (i * pageSize * 100 / total),
                        "正在删热词数据：" + (i * pageSize) + "/" + total);
                LambdaQueryWrapper<CmsHotWordDO> wrapper = new LambdaQueryWrapper<CmsHotWordDO>()
                        .eq(CmsHotWordDO::getOwner, siteId)
                        .last("limit " + pageSize);
                this.hotWordService.deleteByQuery(wrapper);
            }
        } catch (Exception e) {
            AsyncTaskManager.addErrMessage("删除热词数据错误：" + e.getMessage());
            log.error("Delete hot word failed on site[{}] delete", siteId);
        }
        try {
            // 删除TAG词分组数据
            total = this.tagWordGroupService.selectCountByOwner(siteId);
            for (int i = 0; i * pageSize < total; i++) {
                AsyncTaskManager.setTaskProgressInfo((int) (i * pageSize * 100 / total),
                        "正在删除TAG词分组数据：" + (i * pageSize) + "/" + total);
                LambdaQueryWrapper<CmsTagWordGroupDO> wrapper = new LambdaQueryWrapper<CmsTagWordGroupDO>()
                        .eq(CmsTagWordGroupDO::getOwner, siteId).last("limit " + pageSize);
                this.tagWordGroupService.deleteByQuery(wrapper);
            }
        } catch (Exception e) {
            AsyncTaskManager.addErrMessage("删除TAG词分组数据错误：" + e.getMessage());
            log.error("Delete tag word group failed on site[{}] delete", siteId);
        }
        try {
            // 删除TAG词数据
            total = this.tagWordService.selectCountByOwner(siteId);
            for (int i = 0; i * pageSize < total; i++) {
                AsyncTaskManager.setTaskProgressInfo((int) (i * pageSize * 100 / total),
                        "正在删除TAG词数据：" + (i * pageSize) + "/" + total);
                LambdaQueryWrapper<CmsTagWordDO> wrapper = new LambdaQueryWrapper<CmsTagWordDO>()
                        .eq(CmsTagWordDO::getOwner, siteId).last("limit " + pageSize);
                this.tagWordService.deleteByQuery(wrapper);
            }
        } catch (Exception e) {
            AsyncTaskManager.addErrMessage("删除TAG词数据错误：" + e.getMessage());
            log.error("Delete tag word failed on site[{}] delete", siteId);
        }
    }
}
