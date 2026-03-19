package cn.iocoder.yudao.module.cms.service.content.article;

import cn.iocoder.yudao.module.cms.dal.dao.BCmsArticleDAO;
import cn.iocoder.yudao.module.cms.dal.dao.CmsArticleDAO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.article.BCmsArticle;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.article.BCmsArticleMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.article.CmsArticleMapper;
import cn.iocoder.yudao.module.cms.service.content.IArticleBodyFormat;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.*;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.article.CmsArticleDO;

/**
 * 文章详情 Service 实现类
 *
 * @author Lilia
 */
@Slf4j
@Service
@Validated
@RequiredArgsConstructor
public class CmsArticleServiceImpl implements CmsArticleService {

    private final BCmsArticleDAO backupDAO;

    private final CmsArticleMapper articleMapper;

    private final BCmsArticleMapper backupMapper;

    private final Map<String, IArticleBodyFormat> articleBodyFormatMap;


    @Override
    public CmsArticleDAO dao() {
        return new CmsArticleDAO(articleMapper, backupMapper, backupDAO);
    }

    @Override
    public IArticleBodyFormat getArticleBodyFormat(String format) {
        return articleBodyFormatMap.get(IArticleBodyFormat.BEAN_PREFIX + format);
    }

    @Override
    public void beforeSiteDelete(CmsSiteDO site) {
        Long siteId = site.getId();
        int pageSize = 1000;
        // 删除文章数据
        try {
            long total = this.dao().countBySiteId(siteId);
            for (long i = 0; i * pageSize < total; i++) {
                AsyncTaskManager.setTaskProgressInfo((int)  (i * pageSize * 100 / total), "正在删除文章数据：" + (i * pageSize) + "/" + total);

                List<Long> contentIds = this.dao().pageBySiteId(
                        new Page<>(0, pageSize, false),
                        siteId,
                        List.of(CmsArticleDO::getContentId)
                ).getRecords().stream().map(CmsArticleDO::getContentId).toList();
                this.dao().removeBatchByIds(contentIds);
            }
        } catch (Exception e) {
            AsyncTaskManager.addErrMessage("删除文章数据错误：" + e.getMessage());
            log.error("Delete article failed on site[{}] delete.", siteId, e);
        }
        // 删除文章备份数据
        try {
            long total = this.dao().countBackupBySiteId(siteId);
            for (long i = 0; i * pageSize < total; i++) {
                AsyncTaskManager.setTaskProgressInfo((int)  (i * pageSize * 100 / total), "正在删除文章备份数据：" + (i * pageSize) + "/" + total);
                List<Long> backupIds = this.dao().pageBackupBySiteId(
                        new Page<>(0, pageSize, false),
                        siteId,
                        List.of(BCmsArticle::getBackupId)
                ).getRecords().stream().map(BCmsArticle::getBackupId).toList();
                this.dao().removeBackupBatchByIds(backupIds);
            }
        } catch (Exception e) {
            AsyncTaskManager.addErrMessage("删除文章备份数据错误：" + e.getMessage());
            log.error("Delete backup article failed on site[{}] delete.", site.getId(), e);
        }
    }

}