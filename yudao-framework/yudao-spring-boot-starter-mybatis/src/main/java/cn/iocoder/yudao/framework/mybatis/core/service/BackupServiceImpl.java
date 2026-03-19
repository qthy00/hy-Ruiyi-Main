package cn.iocoder.yudao.framework.mybatis.core.service;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.datasource.core.enums.DataSourceEnum;
import cn.iocoder.yudao.framework.datasource.domain.IBackupEntity;
import cn.iocoder.yudao.framework.datasource.domain.IBackupable;
import cn.iocoder.yudao.framework.mybatis.core.query.MPJLambdaWrapperX;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import jakarta.annotation.Resource;
import lombok.Getter;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/24 15:45
 **/
@Getter
public class BackupServiceImpl<M extends BaseMapper<T>,
        T extends IBackupable<B>,
        MB extends BaseMapper<B>,
        B extends IBackupEntity<T>>
        extends ServiceImpl<M, T> implements IBackupService<T, B> {

    @Resource
    private MB backupMapper;

    public BackupServiceImpl(M mainMapper, MB backupMapper) {
        this.backupMapper = backupMapper;
        this.baseMapper = mainMapper;
    }


    @Override
    public MB getBackupMapper() {
        return backupMapper;
    }

    @Override
    public B getBackupById(Long backupEntityId) {
        return backupMapper.selectById(backupEntityId);
    }

    @Override
    public List<B> getBackupByIds(Collection<Long> backupIds) {
        return backupMapper.selectByIds(backupIds);
    }

    public List<B> getBackupByQuery(LambdaQueryWrapper<B> wrapper) {
        return backupMapper.selectList(wrapper);
    }

    @Override
    public B getOneBackup(LambdaQueryWrapper<B> wrapper) {
        return this.backupMapper.selectOne(wrapper);
    }

    @Override
    public void backup(T entity, String backupRemark) {
        B backupEntity = entity.toBackupEntity();
        backupEntity.setBackupRemark(backupRemark);
        backupMapper.insert(backupEntity);
    }

    @Override
    public void backupBatch(List<T> entities, String backupRemark) {
        List<B> backupEntities = entities.stream().map(t -> {
            B backupEntity = t.toBackupEntity();
            backupEntity.setBackupId(IdUtils.getSnowflakeId());
            backupEntity.setBackupRemark(backupRemark);
            return backupEntity;
        }).toList();
        backupMapper.insert(backupEntities);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByIdAndBackup(T entity, String backupRemark) {
        this.removeById(entity);
        this.backup(entity, backupRemark);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByIdsAndBackup(List<T> entities) {
        this.removeByIds(entities);
        this.backupBatch(entities, DataSourceEnum.BACKUP_REMARK_DELETE);
    }



    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAndBackup(Wrapper<T> wrapper, String backupRemark) {
        List<T> list = this.list(wrapper);
        list.forEach(entity -> this.backup(entity, backupRemark));
        this.remove(wrapper);
    }

    @Override
    public void recover(Serializable backupEntityId) {
        B backupEntity = backupMapper.selectById(backupEntityId);
        Objects.requireNonNull(backupEntity);
        this.backupMapper.deleteById(backupEntity);

        T entity = backupEntity.toSourceEntity();
        this.save(entity);
    }

    @Override
    public void recover(B backupEntity) {
        Objects.requireNonNull(backupEntity);
        this.backupMapper.deleteById(backupEntity);

        T entity = backupEntity.toSourceEntity();
        this.save(entity);
    }

    @Override
    public void deleteBackupById(B backupEntity) {
        this.backupMapper.deleteById(backupEntity);
    }

    @Override
    public void deleteBackupById(Serializable backupId) {
        this.backupMapper.deleteById(backupId);
    }

    @Override
    public void deleteBackupByIds(Collection<Serializable> backupIds) {
        this.backupMapper.selectByIds(backupIds);
    }

    @Override
    public void deleteBackups(Wrapper<B> wrapper) {
        this.backupMapper.delete(wrapper);
    }


    @Override
    public List<B> getBackupByQueryWithCatalog(MPJLambdaWrapper<B> wrapper) {
        return this.backupMapper.selectList(wrapper);
    }
}
