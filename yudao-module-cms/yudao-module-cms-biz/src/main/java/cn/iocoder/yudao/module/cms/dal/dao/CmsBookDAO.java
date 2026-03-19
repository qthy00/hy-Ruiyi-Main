package cn.iocoder.yudao.module.cms.dal.dao;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.datasource.core.enums.DataSourceEnum;
import cn.iocoder.yudao.framework.mybatis.core.service.BackupServiceImpl;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.book.BCmsBookDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.book.CmsBookDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.book.BCmsBookMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.book.CmsBookMapper;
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
public class CmsBookDAO extends BackupServiceImpl<CmsBookMapper,
        CmsBookDO,
        BCmsBookMapper,
        BCmsBookDO> {
    private final BCmsBookDAO backupDAO;

    public CmsBookDAO(@Qualifier("cmsBookMapper") CmsBookMapper cmsBookMapper,
                      @Qualifier("bCmsBookMapper") BCmsBookMapper bCmsBookMapper,
                      BCmsBookDAO backupDAO) {
        super(cmsBookMapper, bCmsBookMapper);
        this.backupDAO = backupDAO;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteByContentIdAndBackup(Long contentId) {
        List<CmsBookDO> entities = this.lambdaQuery()
                .eq(CmsBookDO::getContentId, contentId)
                .list();
        List<BCmsBookDO> backupEntities = entities.stream()
                .map(entity -> {
                    BCmsBookDO backupEntity = BeanUtils.toBean(entity, BCmsBookDO.class);
                    backupEntity.setBackupTime(LocalDateTime.now());
                    backupEntity.setBackupRemark(DataSourceEnum.BACKUP_REMARK_DELETE);
                    return backupEntity;
                })
                .toList();
        this.backupDAO.saveBatch(backupEntities);
        this.removeByIds(entities);
    }
}
