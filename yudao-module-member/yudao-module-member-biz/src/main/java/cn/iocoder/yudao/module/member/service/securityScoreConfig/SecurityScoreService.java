package cn.iocoder.yudao.module.member.service.securityScoreConfig;

import cn.iocoder.yudao.framework.common.util.number.NumberUtils;
import cn.iocoder.yudao.module.member.controller.app.securityScoreConfig.vo.AppSecurityScoreRespVO;
import cn.iocoder.yudao.module.member.controller.app.securityScoreConfig.vo.MemberSecurityInfo;
import cn.iocoder.yudao.module.member.dal.dataobject.securityScoreConfig.SecurityScoreConfigDO;
import cn.iocoder.yudao.module.member.dal.mysql.securityScoreConfig.SecurityScoreConfigMapper;
import cn.iocoder.yudao.module.system.api.riskEvent.UserRiskEventApi;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/5/22 04:49
 **/
@Service
public class SecurityScoreService {

    @Resource
    private SecurityScoreConfigMapper  securityScoreConfigMapper;

    @Resource
    private UserRiskEventApi userRiskEventApi;


    public AppSecurityScoreRespVO calculateDetailedSecurityScore(MemberSecurityInfo info) {
        List<SecurityScoreConfigDO> configs = securityScoreConfigMapper.selectList(SecurityScoreConfigDO::getEnabled, true);
        List<AppSecurityScoreRespVO.SecurityItemStatus> list = new ArrayList<>();
        int total = 0;

        for (SecurityScoreConfigDO config : configs) {
            boolean enabled = evaluateStatusByCode(config.getCode(), info);
            String[] keyValues = getKeyValues(config.getCode(), info);
            int itemScore = enabled ? config.getScore() : 0;

            AppSecurityScoreRespVO.SecurityItemStatus item = new AppSecurityScoreRespVO.SecurityItemStatus();
            item.setItem(config.getName());
            item.setScore(itemScore);
            item.setEnabled(enabled);
            item.setKey(keyValues[0]);
            item.setValue(keyValues[1]);
            list.add(item);

            total += itemScore;
        }

        AppSecurityScoreRespVO resp = new AppSecurityScoreRespVO();
        resp.setTotalScore(Math.min(total, 100));
        resp.setItems(list);
        resp.setLevel(getLevel(total));
        return resp;
    }

    private boolean evaluateStatusByCode(String code, MemberSecurityInfo info) {
        return switch (code) {
            case "PASSWORD" -> info.hasPassword();
            case "STRONG_PASSWORD" -> isStrongPassword(info.getPassword());
            case "BIND_MOBILE" -> info.isMobileBound();
            case "BIND_EMAIL" -> info.isEmailBound();
            case "REAL_NAME" -> info.isRealNameVerified();
            case "TWO_FACTOR" -> info.isTwoFactorEnabled();
            case "DEVICE_MANAGEMENT" -> info.getDeviceManagement();
            case "SECURITY_NOTIFICATION" -> info.getSecurityNotify();
            case "NO_RISK_BEHAVIOR" -> isNoRiskBehavior(info.getUserId());
            default -> false;
        };
    }

    private String[] getKeyValues(String code, MemberSecurityInfo info) {
        String[] keyValues = new String[2];
        return switch (code) {
            case "BIND_MOBILE" -> new String[]{"mobile", NumberUtils.maskMobile(info.getMobile())};
            case "BIND_EMAIL" -> new String[]{"email", NumberUtils.maskEmail(info.getEmail())};
            case "REAL_NAME" -> new String[]{"realName", String.valueOf(info.isRealNameVerified())};
            case "TWO_FACTOR" -> new String[]{"twoFactor", String.valueOf(info.isTwoFactorEnabled())};
            case "DEVICE_MANAGEMENT" -> new String[]{"deviceManagement", String.valueOf(info.getDeviceManagement())};
            case "SECURITY_NOTIFICATION" -> new String[]{"securityNotify", String.valueOf(info.getSecurityNotify())};
            default -> keyValues;
        };

    }

    private boolean isNoRiskBehavior(Long userId) {
        // 查询高风险事件表
        boolean hasRiskEvent = userRiskEventApi.hasRecentHighRiskEvent(userId, 30);
        return !hasRiskEvent;
    }


    private boolean isStrongPassword(String password) {
        if (password == null || password.length() < 8) return false;
        return password.matches("(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,}");
    }

    private String getLevel(int score) {
        if (score >= 90) return "优秀";
        if (score >= 60) return "良好";
        return "低";
    }
}
