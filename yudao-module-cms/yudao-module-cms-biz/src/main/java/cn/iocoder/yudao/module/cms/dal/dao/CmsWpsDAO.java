package cn.iocoder.yudao.module.cms.dal.dao;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.datasource.core.enums.DataSourceEnum;
import cn.iocoder.yudao.framework.mybatis.core.service.BackupServiceImpl;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.wps.BCmsWpsDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.wps.CmsWpsDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.wps.BCmsWpsMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.wps.CmsWpsMapper;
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
public class CmsWpsDAO extends BackupServiceImpl<CmsWpsMapper,
        CmsWpsDO,
        BCmsWpsMapper,
        BCmsWpsDO> {
    private final BCmsWpsDAO backupDAO;

    public CmsWpsDAO(@Qualifier("cmsWpsMapper") CmsWpsMapper cmsWpsMapper,
                     @Qualifier("bCmsWpsMapper") BCmsWpsMapper bCmsWpsMapper,
                     BCmsWpsDAO backupDAO) {
        super(cmsWpsMapper, bCmsWpsMapper);
        this.backupDAO = backupDAO;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteByContentIdAndBackup(Long contentId) {
        List<CmsWpsDO> entities = this.lambdaQuery()
                .eq(CmsWpsDO::getContentId, contentId)
                .list();
        List<BCmsWpsDO> backupEntities = entities.stream()
                .map(entity -> {
                    BCmsWpsDO backupEntity = BeanUtils.toBean(entity, BCmsWpsDO.class);
                    backupEntity.setBackupTime(LocalDateTime.now());
                    backupEntity.setBackupRemark(DataSourceEnum.BACKUP_REMARK_DELETE);
                    return backupEntity;
                })
                .toList();
        this.backupDAO.saveBatch(backupEntities);
        this.removeByIds(entities);
    }
}
