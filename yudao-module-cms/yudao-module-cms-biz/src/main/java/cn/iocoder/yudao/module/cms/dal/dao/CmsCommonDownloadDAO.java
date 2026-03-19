package cn.iocoder.yudao.module.cms.dal.dao;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.datasource.core.enums.DataSourceEnum;
import cn.iocoder.yudao.framework.mybatis.core.service.BackupServiceImpl;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.download.BCmsCommonDownloadDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.download.CmsCommonDownloadDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.download.BCmsCommonDownloadMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.download.CmsCommonDownloadMapper;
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
public class CmsCommonDownloadDAO extends BackupServiceImpl<CmsCommonDownloadMapper,
        CmsCommonDownloadDO,
        BCmsCommonDownloadMapper,
        BCmsCommonDownloadDO> {
    private final BCmsCommonDownloadDAO backupDAO;

    public CmsCommonDownloadDAO(@Qualifier("cmsCommonDownloadMapper") CmsCommonDownloadMapper cmsCommonDownloadMapper,
                                @Qualifier("bCmsCommonDownloadMapper") BCmsCommonDownloadMapper bCmsCommonDownloadMapper,
                                BCmsCommonDownloadDAO backupDAO) {
        super(cmsCommonDownloadMapper, bCmsCommonDownloadMapper);
        this.backupDAO = backupDAO;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteByContentIdAndBackup(Long contentId) {
        List<CmsCommonDownloadDO> entities = this.lambdaQuery()
                .eq(CmsCommonDownloadDO::getContentId, contentId)
                .list();
        List<BCmsCommonDownloadDO> backupEntities = entities.stream()
                .map(entity -> {
                    BCmsCommonDownloadDO backupEntity = BeanUtils.toBean(entity, BCmsCommonDownloadDO.class);
                    backupEntity.setBackupTime(LocalDateTime.now());
                    backupEntity.setBackupRemark(DataSourceEnum.BACKUP_REMARK_DELETE);
                    return backupEntity;
                })
                .toList();
        this.backupDAO.saveBatch(backupEntities);
        this.removeByIds(entities);
    }
}
