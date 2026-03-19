package cn.iocoder.yudao.module.cms.dal.dao;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.framework.datasource.core.enums.DataSourceEnum;
import cn.iocoder.yudao.framework.mybatis.core.service.BackupServiceImpl;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.tools.BCmsToolsDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.tools.CmsToolsDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.tools.BCmsToolsMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.tools.CmsToolsMapper;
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
public class CmsToolsDAO extends BackupServiceImpl<CmsToolsMapper, CmsToolsDO,
        BCmsToolsMapper, BCmsToolsDO> {

    private final BCmsToolsDAO backupDAO;

    @Autowired
    public CmsToolsDAO(@Qualifier("cmsToolsMapper") CmsToolsMapper cmsToolsMapper,
                       @Qualifier("bCmsToolsMapper") BCmsToolsMapper bCmsToolsMapper,
                       BCmsToolsDAO backupDAO) {
        super(cmsToolsMapper, bCmsToolsMapper);
        this.backupDAO = backupDAO;
    }

    public long countBySiteId(Long siteId) {
        if (!IdUtils.validate(siteId)) {
            return 0;
        }
        return this.count(new LambdaQueryWrapper<CmsToolsDO>()
                .eq(CmsToolsDO::getSiteId, siteId));
    }

    public Page<CmsToolsDO> pageBySiteId(Page<CmsToolsDO> page, Long siteId, List<SFunction<CmsToolsDO, ?>> columns) {
        if (!IdUtils.validate(siteId)) {
            return page;
        }
        LambdaQueryWrapper<CmsToolsDO> q = new LambdaQueryWrapper<CmsToolsDO>()
                .select(StrUtils.isNotEmpty(columns), columns)
                .eq(CmsToolsDO::getSiteId, siteId);
        return this.page(page, q);
    }

    public long countBackupBySiteId(Long siteId) {
        if (!IdUtils.validate(siteId)) {
            return 0;
        }
        return this.getBackupMapper().selectCount(new LambdaQueryWrapper<BCmsToolsDO>()
                .eq(BCmsToolsDO::getSiteId, siteId));
    }

    public Page<BCmsToolsDO> pageBackupBySiteId(Page<BCmsToolsDO> page, Long siteId, List<SFunction<BCmsToolsDO, ?>> columns) {
        if (!IdUtils.validate(siteId)) {
            return page;
        }
        return this.getBackupMapper().selectPage(page, new LambdaQueryWrapper<BCmsToolsDO>()
                .select(StrUtils.isNotEmpty(columns), columns)
                .eq(BCmsToolsDO::getSiteId, siteId));
    }

    public void removeBackupBatchByIds(List<Long> backupIds) {
        if (StrUtils.isEmpty(backupIds)) {
            return;
        }
        this.getBackupMapper().deleteByIds(backupIds);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteByContentIdAndBackup(Long contentId, String operator) {
        List<CmsToolsDO> entities = this.lambdaQuery()
                .eq(CmsToolsDO::getContentId, contentId)
                .list();
        deleteBatchAndBackup(operator, entities);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteByContentIdAndBackup(List<Long> contentIds, String operator) {
        List<CmsToolsDO> entities = this.lambdaQuery()
                .in(CmsToolsDO::getContentId, contentIds)
                .list();
        deleteBatchAndBackup(operator, entities);
    }

    private void deleteBatchAndBackup(String operator, List<CmsToolsDO> entities) {
        List<BCmsToolsDO> backupEntities = entities.stream()
                .map(entity -> {
                    BCmsToolsDO backupEntity = BeanUtils.toBean(entity, BCmsToolsDO.class);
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
