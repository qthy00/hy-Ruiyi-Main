package cn.iocoder.yudao.module.system.enums.riskEvent;

/**
 * @author Lilia
 * @Description
 * @date 2025/5/22 16:50
 **/
public enum UserRiskTypeEnum {

    LOGIN_FAILURE,
    MULTI_DEVICE, // 多设备登录
    RISKY_IP,
    FREQUENT_PASSWORD_CHANGE,
    SUSPICIOUS_UA, // UA 非常见设备
    BOT_LOGIN_ATTEMPT, // 机器人登录，短时间高频请求
    HIGH_RISK_SCORE

}
