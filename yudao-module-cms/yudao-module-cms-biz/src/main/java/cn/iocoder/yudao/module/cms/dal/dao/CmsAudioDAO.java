package cn.iocoder.yudao.module.cms.dal.dao;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.datasource.core.enums.DataSourceEnum;
import cn.iocoder.yudao.framework.mybatis.core.service.BackupServiceImpl;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.BCmsAudio;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.CmsAudioDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.media.BCmsAudioMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.media.CmsAudioMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/5 10:29
 **/
@Component
public class CmsAudioDAO extends BackupServiceImpl<CmsAudioMapper, CmsAudioDO, BCmsAudioMapper, BCmsAudio> {

    private final BCmsAudioDAO backupDAO;

    @Autowired
    public CmsAudioDAO(@Qualifier("cmsAudioMapper") CmsAudioMapper cmsAudioMapper,
                       @Qualifier("bCmsAudioMapper") BCmsAudioMapper bCmsAudioMapper,
                       BCmsAudioDAO backupDAO) {
        super(cmsAudioMapper, bCmsAudioMapper);
        this.backupDAO = backupDAO;
    }


    @Transactional(rollbackFor = Exception.class)
    public void deleteByContentIdAndBackup(Long contentId, String operator) {
        List<CmsAudioDO> entities = this.lambdaQuery()
                .eq(CmsAudioDO::getContentId, contentId)
                .list();
        deleteBatchAndBackup(operator, entities);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteByContentIdAndBackup(List<Long> contentIds, String operator) {
        List<CmsAudioDO> entities = this.lambdaQuery()
                .in(CmsAudioDO::getContentId, contentIds)
                .list();
        deleteBatchAndBackup(operator, entities);
    }

    private void deleteBatchAndBackup(String operator, List<CmsAudioDO> entities) {
        List<BCmsAudio> backupEntities = entities.stream()
                .map(entity -> {
                    BCmsAudio backupEntity = BeanUtils.toBean(entity, BCmsAudio.class);
                    backupEntity.setBackupTime(LocalDateTime.now());
                    backupEntity.setBackupRemark(DataSourceEnum.BACKUP_REMARK_DELETE);
                    backupEntity.setBackupBy(operator);
                    return backupEntity;
                })
                .toList();
        this.backupDAO.saveBatch(backupEntities);
        this.removeByIds(entities);
    }
}
