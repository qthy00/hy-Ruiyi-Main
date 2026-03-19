package cn.iocoder.yudao.module.cms.dal.dao;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.datasource.core.enums.DataSourceEnum;
import cn.iocoder.yudao.framework.mybatis.core.service.BackupServiceImpl;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.BCmsImage;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.CmsImageDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.media.BCmsImageMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.media.CmsImageMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/5 11:22
 **/
@Component
public class CmsImageDAO extends BackupServiceImpl<CmsImageMapper, CmsImageDO, BCmsImageMapper, BCmsImage> {

    private final BCmsImageDAO backupDAO;

    @Autowired
    public CmsImageDAO(@Qualifier("cmsImageMapper") CmsImageMapper mainMapper,
                       @Qualifier("bCmsImageMapper") BCmsImageMapper backupMapper, BCmsImageDAO backupDAO) {
        super(mainMapper, backupMapper);
        this.backupDAO = backupDAO;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteByContentIdAndBackup(Long contentId, String operator) {
        List<CmsImageDO> entities = this.lambdaQuery()
                .eq(CmsImageDO::getContentId, contentId)
                .list();
        deleteBatchAndBackup(operator, entities);
    }


    @Transactional(rollbackFor = Exception.class)
    public void deleteByContentIdAndBackup(List<Long> contentIds, String operator) {
        List<CmsImageDO> entities = this.lambdaQuery()
                .in(CmsImageDO::getContentId, contentIds)
                .list();
        deleteBatchAndBackup(operator, entities);
    }


    private void deleteBatchAndBackup(String operator, List<CmsImageDO> entities) {
        List<BCmsImage> backupEntities = entities.stream()
                .map(entity -> {
                    BCmsImage backupEntity = BeanUtils.toBean(entity, BCmsImage.class);
                    backupEntity.setBackupId(IdUtils.getSnowflakeId());
                    backupEntity.setBackupTime(LocalDateTime.now());
                    backupEntity.setBackupBy(operator);
                    backupEntity.setBackupRemark(DataSourceEnum.BACKUP_REMARK_DELETE);
                    return backupEntity;
                })
                .toList();
        this.backupDAO.saveBatch(backupEntities);
        this.removeByIds(entities);
    }
}
