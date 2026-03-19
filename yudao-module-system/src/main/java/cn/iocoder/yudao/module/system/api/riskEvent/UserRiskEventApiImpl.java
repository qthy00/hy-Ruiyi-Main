package cn.iocoder.yudao.module.system.api.riskEvent;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.controller.admin.riskEvent.vo.UserRiskEventSaveReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.riskEvent.UserRiskEventDO;
import cn.iocoder.yudao.module.system.service.riskEvent.UserRiskEventService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户风险行为 API 实现类
 *
 * @author 芋道源码
 */
@Service
public class UserRiskEventApiImpl implements UserRiskEventApi{

    @Resource
    private UserRiskEventService userRiskEventService;

    @Override
    public void recordRiskEvent(UserRiskEventDTO reqVO) {
        userRiskEventService.recordRiskEvent(BeanUtils.toBean(reqVO, UserRiskEventSaveReqVO.class));
    }

    @Override
    public List<UserRiskEventDTO> getRecentEvents(Long userId, int limit) {
        List<UserRiskEventDO> recentEvents = userRiskEventService.getRecentEvents(userId, limit);
        return BeanUtils.toBean(recentEvents, UserRiskEventDTO.class);
    }

    @Override
    public boolean hasRecentHighRiskEvent(Long userId, int days) {
        return userRiskEventService.hasRecentHighRiskEvent(userId, days);
    }

    @Override
    public long countPasswordChangeEvents(Long userId, LocalDateTime since) {
        return userRiskEventService.countPasswordChangeEvents(userId, since);
    }
}
