package cn.iocoder.yudao.module.cms.service.content;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.article.ArticleVO;
import cn.iocoder.yudao.module.cms.dal.dao.CmsArticleDAO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.BCmsArticle;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.mysql.media.BCmsAudioMapper;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsArticleDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsArticleMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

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

    private final CmsArticleMapper articleMapper;

    private final CmsArticleDAO dao;

    private final Map<String, IArticleBodyFormat> articleBodyFormatMap;


    @Override
    public CmsArticleDAO dao() {
        return this.dao;
    }

    @Override
    public IArticleBodyFormat getArticleBodyFormat(String format) {
        return articleBodyFormatMap.get(IArticleBodyFormat.BEAN_PREFIX + format);
    }


    @Override
    public Long createArticle(CmsArticleSaveReqVO createReqVO) {
        // 插入
        CmsArticleDO article = BeanUtils.toBean(createReqVO, CmsArticleDO.class);
        articleMapper.insert(article);
        // 返回
        return article.getContentId();
    }

    @Override
    public void updateArticle(CmsArticleSaveReqVO updateReqVO) {
        // 校验存在
        validateArticleExists(updateReqVO.getContentId());
        // 更新
        CmsArticleDO updateObj = BeanUtils.toBean(updateReqVO, CmsArticleDO.class);
        articleMapper.updateById(updateObj);
    }

    @Override
    public void deleteArticle(Long id) {
        // 校验存在
        validateArticleExists(id);
        // 删除
        articleMapper.deleteById(id);
    }

    private void validateArticleExists(Long id) {
        if (articleMapper.selectById(id) == null) {
            throw exception(ARTICLE_NOT_EXISTS);
        }
    }

    @Override
    public CmsArticleDO getArticle(Long id) {
        return articleMapper.selectById(id);
    }

    @Override
    public PageResult<CmsArticleDO> getArticlePage(CmsArticlePageReqVO pageReqVO) {
        return articleMapper.selectPage(pageReqVO);
    }

    @Override
    public void afterContentEditorInit(ContentVO content) {
        if (content instanceof ArticleVO vo) {
            IArticleBodyFormat articleBodyFormat = this.getArticleBodyFormat(vo.getFormat());
            if (Objects.nonNull(articleBodyFormat)) {
                vo.setContentHtml(articleBodyFormat.initEditor(vo.getContentHtml()));
            } else {
                log.warn("Unsupported article body format: {}", vo.getFormat());
            }
        }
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