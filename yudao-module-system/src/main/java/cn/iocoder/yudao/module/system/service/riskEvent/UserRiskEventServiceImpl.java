package cn.iocoder.yudao.module.system.service.riskEvent;

import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.enums.riskEvent.UserRiskTypeEnum;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.*;
import cn.iocoder.yudao.module.system.controller.admin.riskEvent.vo.*;
import cn.iocoder.yudao.module.system.dal.dataobject.riskEvent.UserRiskEventDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.system.dal.mysql.riskEvent.UserRiskEventMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.*;

/**
 * 用户风险行为 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class UserRiskEventServiceImpl implements UserRiskEventService {

    @Resource
    private UserRiskEventMapper userRiskEventMapper;

    @Override
    public Long createUserRiskEvent(UserRiskEventSaveReqVO createReqVO) {
        // 插入
        UserRiskEventDO userRiskEvent = BeanUtils.toBean(createReqVO, UserRiskEventDO.class);
        userRiskEventMapper.insert(userRiskEvent);
        // 返回
        return userRiskEvent.getId();
    }

    @Override
    public void recordRiskEvent(UserRiskEventSaveReqVO reqVO) {
        UserRiskEventDO userRiskEvent = BeanUtils.toBean(reqVO, UserRiskEventDO.class);
        userRiskEventMapper.insert(userRiskEvent);
    }

    @Override
    public void updateUserRiskEvent(UserRiskEventSaveReqVO updateReqVO) {
        // 校验存在
        validateUserRiskEventExists(updateReqVO.getId());
        // 更新
        UserRiskEventDO updateObj = BeanUtils.toBean(updateReqVO, UserRiskEventDO.class);
        userRiskEventMapper.updateById(updateObj);
    }

    @Override
    public void deleteUserRiskEvent(Long id) {
        // 校验存在
        validateUserRiskEventExists(id);
        // 删除
        userRiskEventMapper.deleteById(id);
    }

    private void validateUserRiskEventExists(Long id) {
        if (userRiskEventMapper.selectById(id) == null) {
            throw exception(USER_RISK_EVENT_NOT_EXISTS);
        }
    }

    @Override
    public UserRiskEventDO getUserRiskEvent(Long id) {
        return userRiskEventMapper.selectById(id);
    }

    @Override
    public PageResult<UserRiskEventDO> getUserRiskEventPage(UserRiskEventPageReqVO pageReqVO) {
        return userRiskEventMapper.selectPage(pageReqVO);
    }

    @Override
    public List<UserRiskEventDO> getRecentEvents(Long userId, int limit) {
        return userRiskEventMapper.selectList(
                new LambdaQueryWrapperX<UserRiskEventDO>()
                        .eq(UserRiskEventDO::getUserId, userId)
                        .orderByDesc(UserRiskEventDO::getCreateTime)
                        .last("limit " + limit)
        );
    }

    @Override
    public boolean hasRecentHighRiskEvent(Long userId, int days) {
        LocalDateTime dateTime = LocalDateTime.now().minusDays(days);
        Long count = userRiskEventMapper.selectCount(
                new LambdaQueryWrapperX<UserRiskEventDO>()
                        .eq(UserRiskEventDO::getUserId, userId)
                        .eq(UserRiskEventDO::getUserType, UserTypeEnum.MEMBER)
                        .ge(UserRiskEventDO::getCreateTime, dateTime));

        return count > 0;
    }

    @Override
    public long countPasswordChangeEvents(Long userId, LocalDateTime since) {
        return userRiskEventMapper.selectCount(
                new LambdaQueryWrapperX<UserRiskEventDO>()
                        .eq(UserRiskEventDO::getUserId, userId)
                        .eq(UserRiskEventDO::getUserType, UserTypeEnum.MEMBER)
                        .eq(UserRiskEventDO::getRiskType, UserRiskTypeEnum.FREQUENT_PASSWORD_CHANGE)
                        .ge(UserRiskEventDO::getCreateTime, since)
        );

    }

}