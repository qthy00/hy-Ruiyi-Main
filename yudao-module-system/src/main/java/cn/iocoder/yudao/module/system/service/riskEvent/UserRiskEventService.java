package cn.iocoder.yudao.module.system.service.riskEvent;

import java.time.LocalDateTime;
import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.system.controller.admin.riskEvent.vo.*;
import cn.iocoder.yudao.module.system.dal.dataobject.riskEvent.UserRiskEventDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 用户风险行为 Service 接口
 *
 * @author Lilia
 */
public interface UserRiskEventService {

    /**
     * 创建用户风险行为
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createUserRiskEvent(@Valid UserRiskEventSaveReqVO createReqVO);

    void recordRiskEvent(UserRiskEventSaveReqVO reqVO);

    /**
     * 更新用户风险行为
     *
     * @param updateReqVO 更新信息
     */
    void updateUserRiskEvent(@Valid UserRiskEventSaveReqVO updateReqVO);

    /**
     * 删除用户风险行为
     *
     * @param id 编号
     */
    void deleteUserRiskEvent(Long id);

    /**
     * 获得用户风险行为
     *
     * @param id 编号
     * @return 用户风险行为
     */
    UserRiskEventDO getUserRiskEvent(Long id);

    /**
     * 获得用户风险行为分页
     *
     * @param pageReqVO 分页查询
     * @return 用户风险行为分页
     */
    PageResult<UserRiskEventDO> getUserRiskEventPage(UserRiskEventPageReqVO pageReqVO);


    List<UserRiskEventDO> getRecentEvents(Long userId, int limit);

    boolean hasRecentHighRiskEvent(Long userId, int days);

    long countPasswordChangeEvents(Long userId, LocalDateTime since);
}