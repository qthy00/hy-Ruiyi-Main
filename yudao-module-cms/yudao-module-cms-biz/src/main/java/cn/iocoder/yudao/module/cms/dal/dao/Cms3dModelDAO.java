package cn.iocoder.yudao.module.cms.dal.dao;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.datasource.core.enums.DataSourceEnum;
import cn.iocoder.yudao.framework.mybatis.core.service.BackupServiceImpl;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.threeD.BCms3dModelDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.threeD.Cms3dModelDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.threeD.BCms3dModelMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.threeD.Cms3dModelMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/10/28 17:57
 **/
@Component
public class Cms3dModelDAO extends BackupServiceImpl<Cms3dModelMapper,
        Cms3dModelDO,
        BCms3dModelMapper,
        BCms3dModelDO> {
    private final BCms3dModelDAO backupDAO;

    public Cms3dModelDAO(@Qualifier("cms3dModelMapper") Cms3dModelMapper cms3dModelMapper,
                         @Qualifier("bCms3dModelMapper") BCms3dModelMapper bCms3dModelMapper,
                         BCms3dModelDAO backupDAO) {
        super(cms3dModelMapper, bCms3dModelMapper);
        this.backupDAO = backupDAO;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteByContentIdAndBackup(Long contentId) {
        List<Cms3dModelDO> entities = this.lambdaQuery()
                .eq(Cms3dModelDO::getContentId, contentId)
                .list();
        List<BCms3dModelDO> backupEntities = entities.stream()
                .map(entity -> {
                    BCms3dModelDO backupEntity = BeanUtils.toBean(entity, BCms3dModelDO.class);
                    backupEntity.setBackupTime(LocalDateTime.now());
                    backupEntity.setBackupRemark(DataSourceEnum.BACKUP_REMARK_DELETE);
                    return backupEntity;
                })
                .toList();
        this.backupDAO.saveBatch(backupEntities);
        this.removeByIds(entities);
    }
}
