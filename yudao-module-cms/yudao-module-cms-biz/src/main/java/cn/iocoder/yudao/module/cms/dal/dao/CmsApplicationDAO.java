package cn.iocoder.yudao.module.cms.dal.dao;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.datasource.core.enums.DataSourceEnum;
import cn.iocoder.yudao.framework.mybatis.core.service.BackupServiceImpl;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.application.BCmsApplicationDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.application.CmsApplicationDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.application.BCmsApplicationMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.application.CmsApplicationMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/4/8 17:48
 **/
@Component
public class CmsApplicationDAO extends BackupServiceImpl<CmsApplicationMapper,
                                                        CmsApplicationDO,
                                                        BCmsApplicationMapper,
                                                        BCmsApplicationDO> {
    private final BCmsApplicationDAO backupDAO;

    public CmsApplicationDAO(@Qualifier("cmsApplicationMapper") CmsApplicationMapper cmsApplicationMapper,
                             @Qualifier("bCmsApplicationMapper") BCmsApplicationMapper bCmsApplicationMapper,
                             BCmsApplicationDAO backupDAO) {
        super(cmsApplicationMapper, bCmsApplicationMapper);
        this.backupDAO = backupDAO;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteByContentIdAndBackup(Long contentId) {
        List<CmsApplicationDO> entities = this.lambdaQuery()
                .eq(CmsApplicationDO::getContentId, contentId)
                .list();
        List<BCmsApplicationDO> backupEntities = entities.stream()
                .map(entity -> {
                    BCmsApplicationDO backupEntity = BeanUtils.toBean(entity, BCmsApplicationDO.class);
                    backupEntity.setBackupTime(LocalDateTime.now());
                    backupEntity.setBackupRemark(DataSourceEnum.BACKUP_REMARK_DELETE);
                    return backupEntity;
                })
                .toList();
        this.backupDAO.saveBatch(backupEntities);
        this.removeByIds(entities);
    }
}
