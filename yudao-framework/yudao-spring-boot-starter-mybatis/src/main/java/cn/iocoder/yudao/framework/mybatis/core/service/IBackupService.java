package cn.iocoder.yudao.framework.mybatis.core.service;

import cn.iocoder.yudao.framework.datasource.core.enums.DataSourceEnum;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @author Lilia
 * @Description IBackupService
 * @date 2025/2/24 15:43
 **/
public interface IBackupService<T, B> extends IService<T> {

    BaseMapper<B> getBackupMapper();

    B getBackupById(Long backupEntityId);

    List<B> getBackupByIds(Collection<Long> backupIds);

    B getOneBackup(LambdaQueryWrapper<B> wrapper);

    void backup(T entity,  String backupRemark);

    default void deleteByIdAndBackup(T entity) {
        deleteByIdAndBackup(entity, DataSourceEnum.BACKUP_REMARK_DELETE);
    }

    void backupBatch(List<T> entities, String backupRemark);

    @Transactional(rollbackFor = Exception.class)
    void deleteByIdAndBackup(T entity, String backupRemark);


    @Transactional(rollbackFor = Exception.class)
    void deleteByIdsAndBackup(List<T> entities);


    default void deleteAndBackup(Wrapper<T> wrapper) {
        deleteAndBackup(wrapper,  DataSourceEnum.BACKUP_REMARK_DELETE);
    }

    @Transactional(rollbackFor = Exception.class)
    void deleteAndBackup(Wrapper<T> wrapper,  String backupRemark);

    void recover(Serializable backupEntityId);

    void recover(B backupEntity);

    void deleteBackupById(B backupEntity);

    void deleteBackupById(Serializable backupId);

    void deleteBackupByIds(Collection<Serializable> backupIds);

    void deleteBackups(Wrapper<B> wrapper);

    List<B> getBackupByQueryWithCatalog(MPJLambdaWrapper<B> wrapper);
}
