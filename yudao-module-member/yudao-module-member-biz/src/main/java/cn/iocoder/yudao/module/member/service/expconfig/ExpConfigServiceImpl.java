package cn.iocoder.yudao.module.member.service.expconfig;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.date.DateUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.member.controller.admin.expconfig.vo.ExpConfigPageReqVO;
import cn.iocoder.yudao.module.member.controller.admin.expconfig.vo.ExpConfigSaveReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.expconfig.ExpConfigDO;
import cn.iocoder.yudao.module.member.dal.dataobject.level.MemberExperienceRecordDO;
import cn.iocoder.yudao.module.member.dal.dataobject.level.MemberLevelDO;
import cn.iocoder.yudao.module.member.dal.dataobject.level.MemberLevelRecordDO;
import cn.iocoder.yudao.module.member.dal.mysql.expconfig.ExpConfigMapper;
import cn.iocoder.yudao.module.member.service.level.LevelManager;
import cn.iocoder.yudao.module.member.service.level.MemberExperienceRecordService;
import cn.iocoder.yudao.module.member.service.level.MemberLevelRecordService;
import cn.iocoder.yudao.module.member.service.level.MemberLevelService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.EXP_CONFIG_NOT_EXISTS;

/**
 * 指定行为，获取奖励配置表 Service 实现类
 *
 * @author 叶福东
 */
@Service
@Validated
@RequiredArgsConstructor
public class ExpConfigServiceImpl implements ExpConfigService {

    private final ExpConfigMapper expConfigMapper;

    private final MemberLevelService memberLevelConfigService;

    private final MemberLevelRecordService memberLevelRecordService;

    private final MemberExperienceRecordService expLogService;

    private final RedissonClient redissonClient;

    @Override
    public Long createExpConfig(ExpConfigSaveReqVO createReqVO) {
        // 插入
        ExpConfigDO expConfig = BeanUtils.toBean(createReqVO, ExpConfigDO.class);
        expConfigMapper.insert(expConfig);
        // 返回
        return expConfig.getId();
    }

    @Override
    public void updateExpConfig(ExpConfigSaveReqVO updateReqVO) {
        // 校验存在
        validateExpConfigExists(updateReqVO.getId());
        // 更新
        ExpConfigDO updateObj = BeanUtils.toBean(updateReqVO, ExpConfigDO.class);
        expConfigMapper.updateById(updateObj);
    }

    @Override
    public void deleteExpConfig(Long id) {
        // 校验存在
        validateExpConfigExists(id);
        // 删除
        expConfigMapper.deleteById(id);
    }

    private void validateExpConfigExists(Long id) {
        if (expConfigMapper.selectById(id) == null) {
            throw exception(EXP_CONFIG_NOT_EXISTS);
        }
    }

    @Override
    public ExpConfigDO getExpConfig(Long id) {
        return expConfigMapper.selectById(id);
    }

    @Override
    public PageResult<ExpConfigDO> getExpConfigPage(ExpConfigPageReqVO pageReqVO) {
        return expConfigMapper.selectPage(pageReqVO);
    }

    @Override
    @Transactional(rollbackFor = Throwable.class)
    public void triggerExpOperation(String expOpType, Long memberId) {
        // 获取用户锁，避免并发导致经验值错误
        RLock lock = this.redissonClient.getLock("TriggerExpOp_" + memberId);
        lock.lock();
        try {
            List<ExpConfigDO> list = expConfigMapper.selectList(ExpConfigDO::getOpType, expOpType);
            for (ExpConfigDO memberExpOperation : list) {
                String levelType = memberExpOperation.getLevelType();
                MemberLevelRecordDO memberLevel = this.memberLevelRecordService.getLevelByType(memberId, levelType);
                // 校验上限
                if (!this.checkLimit(memberExpOperation, memberId)) {
                    continue;
                }
                // 执行通用经验值变更处理逻辑
                LevelManager levelManager = memberLevelConfigService.getLevelManager(memberExpOperation.getLevelType());
                levelManager.addExp(memberLevel, memberExpOperation.getExp());
                this.memberLevelRecordService.createLevelRecord(memberLevel);
                // 记录经验值变更日志
                MemberExperienceRecordDO expLog = new MemberExperienceRecordDO();
                expLog.setCreateTime(LocalDateTime.now());
                expLog.setLevelType(levelType);
                expLog.setUserId(memberId);
                expLog.setBizType(Integer.valueOf(expOpType));
                expLog.setExperience(memberExpOperation.getExp());
                expLog.setLevel(memberLevel.getLevel());
                expLog.setTotalExperience(memberLevel.getUserExperience());
                this.expLogService.createExperienceRecord(expLog);
            }
        } finally {
            lock.unlock();
        }
    }

    /**
     * 校验日/总次数上限
     *
     * TODO: 数据量可以独立存储操作次数记录进行缓存优化
     */
    private boolean checkLimit(ExpConfigDO memberExpOperation, Long memberId) {
        if (memberExpOperation.getDayLimit() > 0) {
            LambdaQueryWrapper<MemberExperienceRecordDO> wrapper = new LambdaQueryWrapper<MemberExperienceRecordDO>()
                    .eq(MemberExperienceRecordDO::getUserId, memberId)
                    .eq(MemberExperienceRecordDO::getBizType, memberExpOperation.getOpType())
                    .eq(MemberExperienceRecordDO::getLevelType, memberExpOperation.getLevelType())
                    .ge(MemberExperienceRecordDO::getCreateTime, DateUtils.getTodayStart());
            Long dayCount = this.expLogService.selectCountByQuery(wrapper);
            if (dayCount >= memberExpOperation.getDayLimit()) {
                return false;
            }
        }
        if (memberExpOperation.getTotalLimit() > 0) {
            LambdaQueryWrapper<MemberExperienceRecordDO> query = new LambdaQueryWrapper<MemberExperienceRecordDO>()
                    .eq(MemberExperienceRecordDO::getUserId, memberId)
                    .eq(MemberExperienceRecordDO::getBizType, memberExpOperation.getOpType())
                    .eq(MemberExperienceRecordDO::getLevelType, memberExpOperation.getLevelType());
            Long total = this.expLogService.selectCountByQuery(query);
            return total < memberExpOperation.getTotalLimit();
        }
        return true;
    }

}