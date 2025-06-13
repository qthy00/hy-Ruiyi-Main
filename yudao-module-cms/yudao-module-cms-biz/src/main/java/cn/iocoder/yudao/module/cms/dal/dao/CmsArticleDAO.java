package cn.iocoder.yudao.module.cms.dal.dao;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.framework.datasource.core.enums.DataSourceEnum;
import cn.iocoder.yudao.framework.mybatis.core.service.BackupServiceImpl;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.article.BCmsArticle;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.article.CmsArticleDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.article.BCmsArticleMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.article.CmsArticleMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 22:22
 **/
@Component
public class CmsArticleDAO extends BackupServiceImpl<CmsArticleMapper, CmsArticleDO,
        BCmsArticleMapper, BCmsArticle> {

    private final BCmsArticleDAO backupDAO;

    @Autowired
    public CmsArticleDAO(@Qualifier("cmsArticleMapper") CmsArticleMapper cmsArticleMapper,
                       @Qualifier("bCmsArticleMapper") BCmsArticleMapper bCmsArticleMapper,
                         BCmsArticleDAO backupDAO) {
        super(cmsArticleMapper, bCmsArticleMapper);
        this.backupDAO = backupDAO;
    }

    public long countBySiteId(Long siteId) {
        if (!IdUtils.validate(siteId)) {
            return 0;
        }
        return this.count(new LambdaQueryWrapper<CmsArticleDO>()
                .eq(CmsArticleDO::getSiteId, siteId));
    }

    public Page<CmsArticleDO> pageBySiteId(Page<CmsArticleDO> page, Long siteId, List<SFunction<CmsArticleDO, ?>> columns) {
        if (!IdUtils.validate(siteId)) {
            return page;
        }
        LambdaQueryWrapper<CmsArticleDO> q = new LambdaQueryWrapper<CmsArticleDO>()
                .select(StrUtils.isNotEmpty(columns), columns)
                .eq(CmsArticleDO::getSiteId, siteId);
        return this.page(page, q);
    }

    public long countBackupBySiteId(Long siteId) {
        if (!IdUtils.validate(siteId)) {
            return 0;
        }
        return this.getBackupMapper().selectCount(new LambdaQueryWrapper<BCmsArticle>()
                .eq(BCmsArticle::getSiteId, siteId));
    }

    public Page<BCmsArticle> pageBackupBySiteId(Page<BCmsArticle> page, Long siteId, List<SFunction<BCmsArticle, ?>> columns) {
        if (!IdUtils.validate(siteId)) {
            return page;
        }
        return this.getBackupMapper().selectPage(page, new LambdaQueryWrapper<BCmsArticle>()
                .select(StrUtils.isNotEmpty(columns), columns)
                .eq(BCmsArticle::getSiteId, siteId));
    }

    public void removeBackupBatchByIds(List<Long> backupIds) {
        if (StrUtils.isEmpty(backupIds)) {
            return;
        }
        this.getBackupMapper().deleteByIds(backupIds);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteByContentIdAndBackup(Long contentId, String operator) {
        List<CmsArticleDO> entities = this.lambdaQuery()
                .eq(CmsArticleDO::getContentId, contentId)
                .list();
        deleteBatchAndBackup(operator, entities);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteByContentIdAndBackup(List<Long> contentIds, String operator) {
        List<CmsArticleDO> entities = this.lambdaQuery()
                .in(CmsArticleDO::getContentId, contentIds)
                .list();
        deleteBatchAndBackup(operator, entities);
    }

    private void deleteBatchAndBackup(String operator, List<CmsArticleDO> entities) {
        List<BCmsArticle> backupEntities = entities.stream()
                .map(entity -> {
                    BCmsArticle backupEntity = BeanUtils.toBean(entity, BCmsArticle.class);
                    backupEntity.setBackupId(IdUtils.getSnowflakeId());
                    backupEntity.setBackupBy(operator);
                    backupEntity.setBackupTime(LocalDateTime.now());
                    backupEntity.setCreateTime(LocalDateTime.now());
                    backupEntity.setBackupRemark(DataSourceEnum.BACKUP_REMARK_DELETE);
                    return backupEntity;
                })
                .toList();

        this.backupDAO.saveBatch(backupEntities);
        this.removeByIds(entities);
    }

}
