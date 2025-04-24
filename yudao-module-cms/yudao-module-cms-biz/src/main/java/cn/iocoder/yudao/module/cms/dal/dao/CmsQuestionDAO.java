package cn.iocoder.yudao.module.cms.dal.dao;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.framework.datasource.core.enums.DataSourceEnum;
import cn.iocoder.yudao.framework.mybatis.core.service.BackupServiceImpl;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.BCmsQuestionDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.question.BCmsQuestionMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.question.CmsQuestionMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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
 * @date 2025/3/4 22:22
 **/
@Component
public class CmsQuestionDAO extends BackupServiceImpl<CmsQuestionMapper, CmsQuestionDO,
        BCmsQuestionMapper, BCmsQuestionDO> {

    private final BCmsQuestionDAO backupDAO;

    @Autowired
    public CmsQuestionDAO(@Qualifier("cmsQuestionMapper") CmsQuestionMapper cmsQuestionMapper,
                          @Qualifier("bCmsQuestionMapper") BCmsQuestionMapper bCmsQuestionMapper,
                          BCmsQuestionDAO backupDAO) {
        super(cmsQuestionMapper, bCmsQuestionMapper);
        this.backupDAO = backupDAO;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteByContentIdAndBackup(Long contentId, String operator) {
        List<CmsQuestionDO> entities = this.lambdaQuery()
                .eq(CmsQuestionDO::getContentId, contentId)
                .list();
        List<BCmsQuestionDO> backupEntities = entities.stream()
                .map(entity -> {
                    BCmsQuestionDO backupEntity = BeanUtils.toBean(entity, BCmsQuestionDO.class);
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
