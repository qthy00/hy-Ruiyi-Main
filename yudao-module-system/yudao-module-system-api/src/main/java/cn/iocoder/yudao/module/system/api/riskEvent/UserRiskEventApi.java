package cn.iocoder.yudao.module.system.api.riskEvent;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户风险行为 API 接口
 *
 * @author 芋道源码
 */
public interface UserRiskEventApi {

    void recordRiskEvent(UserRiskEventDTO reqVO);

    List<UserRiskEventDTO> getRecentEvents(Long userId, int limit);

    boolean hasRecentHighRiskEvent(Long userId, int days);

    long countPasswordChangeEvents(Long userId, LocalDateTime since);
}
