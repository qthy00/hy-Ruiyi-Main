package cn.iocoder.yudao.module.cms.dal.dao;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.datasource.core.enums.DataSourceEnum;
import cn.iocoder.yudao.framework.mybatis.core.service.BackupServiceImpl;
import cn.iocoder.yudao.module.cms.dal.dataobject.media.BCmsVideo;
import cn.iocoder.yudao.module.cms.dal.dataobject.media.CmsVideoDO;
import cn.iocoder.yudao.module.cms.dal.mysql.media.BCmsVideoMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.media.CmsVideoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/5 11:36
 **/
@Component
public class CmsVideoDAO extends BackupServiceImpl<CmsVideoMapper, CmsVideoDO, BCmsVideoMapper, BCmsVideo> {

    private final BCmsVideoDAO backupDAO;
    @Autowired
    public CmsVideoDAO(@Qualifier("cmsVideoMapper") CmsVideoMapper mainMapper,
                       @Qualifier("bCmsVideoMapper") BCmsVideoMapper backupMapper, BCmsVideoDAO backupDAO) {
        super(mainMapper, backupMapper);
        this.backupDAO = backupDAO;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteByContentIdAndBackup(Long contentId, String operator) {
        List<CmsVideoDO> entities = this.lambdaQuery()
                .eq(CmsVideoDO::getContentId, contentId)
                .list();
        List<BCmsVideo> backupEntities = entities.stream()
                .map(entity -> {
                    BCmsVideo backupEntity = BeanUtils.toBean(entity, BCmsVideo.class);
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
