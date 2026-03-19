package cn.iocoder.yudao.module.cms.dal.dao;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.datasource.core.enums.DataSourceEnum;
import cn.iocoder.yudao.framework.mybatis.core.service.BackupServiceImpl;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.code.BCmsCodeDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.code.CmsCodeDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.code.BCmsCodeMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.code.CmsCodeMapper;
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
public class CmsCodeDAO extends BackupServiceImpl<CmsCodeMapper,
        CmsCodeDO,
        BCmsCodeMapper,
        BCmsCodeDO> {
    private final BCmsCodeDAO backupDAO;

    public CmsCodeDAO(@Qualifier("cmsCodeMapper") CmsCodeMapper cmsCodeMapper,
                      @Qualifier("bCmsCodeMapper") BCmsCodeMapper bCmsCodeMapper,
                      BCmsCodeDAO backupDAO) {
        super(cmsCodeMapper, bCmsCodeMapper);
        this.backupDAO = backupDAO;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteByContentIdAndBackup(Long contentId) {
        List<CmsCodeDO> entities = this.lambdaQuery()
                .eq(CmsCodeDO::getContentId, contentId)
                .list();
        List<BCmsCodeDO> backupEntities = entities.stream()
                .map(entity -> {
                    BCmsCodeDO backupEntity = BeanUtils.toBean(entity, BCmsCodeDO.class);
                    backupEntity.setBackupTime(LocalDateTime.now());
                    backupEntity.setBackupRemark(DataSourceEnum.BACKUP_REMARK_DELETE);
                    return backupEntity;
                })
                .toList();
        this.backupDAO.saveBatch(backupEntities);
        this.removeByIds(entities);
    }
}
