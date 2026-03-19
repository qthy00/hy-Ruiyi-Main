package cn.iocoder.yudao.module.member.enums;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * Member 错误码枚举类
 * <p>
 * member 系统，使用 1-004-000-000 段
 */
public interface ErrorCodeConstants {

    // ========== 用户相关  1-004-001-000 ============
    ErrorCode USER_NOT_EXISTS = new ErrorCode(1_004_001_000, "用户不存在");
    ErrorCode USER_MOBILE_NOT_EXISTS = new ErrorCode(1_004_001_001, "手机号未注册用户");
    ErrorCode USER_MOBILE_USED = new ErrorCode(1_004_001_002, "修改手机失败，该手机号({})已经被使用");
    ErrorCode USER_EMAIL_USED = new ErrorCode(1_004_001_002, "修改邮箱失败，该邮箱号({})已经被使用");
    ErrorCode USER_POINT_NOT_ENOUGH = new ErrorCode(1_004_001_003, "用户积分余额不足");

    // ========== AUTH 模块 1-004-003-000 ==========
    ErrorCode AUTH_LOGIN_BAD_CREDENTIALS = new ErrorCode(1_004_003_000, "登录失败，账号密码不正确");
    ErrorCode AUTH_LOGIN_USER_DISABLED = new ErrorCode(1_004_003_001, "登录失败，账号被禁用");
    ErrorCode AUTH_SOCIAL_USER_NOT_FOUND = new ErrorCode(1_004_003_005, "登录失败，解析不到三方登录信息");
    ErrorCode AUTH_MOBILE_USED = new ErrorCode(1_004_003_007, "手机号已经被使用");
    ErrorCode AUTH_EMAIL_USED = new ErrorCode(1_004_003_007, "该邮箱号已经被使用");
    ErrorCode AUTH_NOT_LOGIN = new ErrorCode(401, "用户未登陆");
    ErrorCode AUTH_MISSING_UUID = new ErrorCode(1_004_003_008, "uuid不能为空");
    ErrorCode AUTH_LOGIN_BAD_PASSWORD = new ErrorCode(1_004_003_009, "登录密码不正确");
    ErrorCode AUTH_USERNAME_EXISTS = new ErrorCode(1_004_003_010, "该用户名已存在");
    ErrorCode AUTH_MEMBER_LOCKED = new ErrorCode(1_004_003_011, "账号已锁定，请稍后再试");
    ErrorCode AUTH_MEMBER_LOCKED_IP = new ErrorCode(1_004_003_012, "IP请求频率异常，账号已锁定，请稍后再试");
    ErrorCode AUTH_MEMBER_WRONG_ACCOUNT = new ErrorCode(1_004_003_013, "手机号或邮箱账号缺失。");

    // ========== 用户收件地址 1-004-004-000 ==========
    ErrorCode ADDRESS_NOT_EXISTS = new ErrorCode(1_004_004_000, "用户收件地址不存在");

    //========== 用户标签 1-004-006-000 ==========
    ErrorCode TAG_NOT_EXISTS = new ErrorCode(1_004_006_000, "用户标签不存在");
    ErrorCode TAG_NAME_EXISTS = new ErrorCode(1_004_006_001, "用户标签已经存在");
    ErrorCode TAG_HAS_USER = new ErrorCode(1_004_006_002, "用户标签下存在用户，无法删除");

    //========== 积分配置 1-004-007-000 ==========

    //========== 积分记录 1-004-008-000 ==========
    ErrorCode POINT_RECORD_BIZ_NOT_SUPPORT = new ErrorCode(1_004_008_000, "用户积分记录业务类型不支持");

    //========== 签到配置 1-004-009-000 ==========
    ErrorCode SIGN_IN_CONFIG_NOT_EXISTS = new ErrorCode(1_004_009_000, "签到天数规则不存在");
    ErrorCode SIGN_IN_CONFIG_EXISTS = new ErrorCode(1_004_009_001, "签到天数规则已存在");

    //========== 签到配置 1-004-010-000 ==========
    ErrorCode SIGN_IN_RECORD_TODAY_EXISTS = new ErrorCode(1_004_010_000, "今日已签到，请勿重复签到");

    //========== 用户等级 1-004-011-000 ==========
    ErrorCode LEVEL_NOT_EXISTS = new ErrorCode(1_004_011_000, "用户等级不存在");
    ErrorCode LEVEL_NAME_EXISTS = new ErrorCode(1_004_011_001, "用户等级名称[{}]已被使用");
    ErrorCode LEVEL_VALUE_EXISTS = new ErrorCode(1_004_011_002, "用户等级值[{}]已被[{}]使用");
    ErrorCode LEVEL_EXPERIENCE_MIN = new ErrorCode(1_004_011_003, "升级经验必须大于上一个等级[{}]设置的升级经验[{}]");
    ErrorCode LEVEL_EXPERIENCE_MAX = new ErrorCode(1_004_011_004, "升级经验必须小于下一个等级[{}]设置的升级经验[{}]");
    ErrorCode LEVEL_HAS_USER = new ErrorCode(1_004_011_005, "用户等级下存在用户，无法删除");

    ErrorCode EXPERIENCE_BIZ_NOT_SUPPORT = new ErrorCode(1_004_011_201, "用户经验业务类型不支持");

    //========== 用户分组 1-004-012-000 ==========
    ErrorCode GROUP_NOT_EXISTS = new ErrorCode(1_004_012_000, "用户分组不存在");
    ErrorCode GROUP_HAS_USER = new ErrorCode(1_004_012_001, "用户分组下存在用户，无法删除");


    // ========== 指定会员行为，获取奖励配置表 1-004-013-000 ==========
    ErrorCode EXP_CONFIG_NOT_EXISTS = new ErrorCode(1_004_013_001, "指定行为，获取奖励配置表不存在");

    // ========== 用户搜索记录表 1_004_014_001 ==========
    ErrorCode SEARCH_HISTORY_NOT_EXISTS = new ErrorCode(1_004_014_001, "用户搜索记录表不存在");

    // ========== 用户关注 1_004_015_001 ==========

    ErrorCode FOLLOW_NOT_EXISTS = new ErrorCode(1_004_015_001, "用户关注表不存在");
    ErrorCode LIKE_NOT_EXISTS = new ErrorCode(1_004_015_002, "用户点赞表不存在");
    ErrorCode FAVORITE_NOT_EXISTS = new ErrorCode(1_004_015_003, "用户收藏表不存在");
    ErrorCode UNSUPPORTED_DATATYPE = new ErrorCode(1_004_015_004, "不支持的数据类型：{}");
    ErrorCode REPEAT_OPERATION = new ErrorCode(1_004_015_004, "重复操作，请稍后再试");



    ErrorCode MEMBER_STAT_DATA_NOT_EXISTS = new ErrorCode(1_004_015_003, "用户统计数据不存在");
    ErrorCode UNSUPPORTED_LEVEL_TYPE = new ErrorCode(1_004_015_004, "不支持的等级类型：{}");


    ErrorCode MEMBER_VIP_NOT_EXISTS = new ErrorCode(1_004_016_001, "会员VIP管理不存在");
    ErrorCode MEMBER_VIP_TYPE_NOT_EXISTS = new ErrorCode(1_004_016_002, "会员VIP类型不存在");


    ErrorCode MEMBER_SETTINGS_NOT_EXISTS = new ErrorCode(1_004_016_003, "会员设置配置不存在");

    ErrorCode MEMBER_DELETION_NOT_EXISTS = new ErrorCode(1_004_016_004, "会员注销记录不存在");

    ErrorCode MEMBER_AGREEMENT_RECORD_NOT_EXISTS = new ErrorCode(1_004_016_005, "用户签署协议记录不存在");
    ErrorCode MEMBER_AGREEMENT_RECORD_SIGNED = new ErrorCode(1_004_016_005, "该用户协议已签署");

    // ========== 用户问题反馈 1_004_017_000 ==========
    ErrorCode MEMBER_FAQ_QUESTION_NOT_EXISTS = new ErrorCode(1_004_017_001, "用户问题反馈记录不存在");

    // ========== 账户安全等级分值配置 1_004_018_001 ==========
    ErrorCode SECURITY_SCORE_CONFIG_NOT_EXISTS = new ErrorCode(1_004_018_001, "账户安全等级分值配置记录不存在");


    // ========== 用户登录设备 1_004_019_001 ==========
    ErrorCode DEVICE_MANAGER_NOT_EXISTS = new ErrorCode(1_004_019_001, "用户登录设备记录不存在");

    // ========== 用户工具访问记录 1_004_020_001 ==========
    ErrorCode TOOL_ACCESS_NOT_EXISTS = new ErrorCode(1_004_020_001, "用户工具访问记录不存在");
    ErrorCode TOOL_ZIP_LOG_NOT_EXISTS = new ErrorCode(1_004_020_002, "zip压缩包 - 行为日志不存在");
    ErrorCode TOOL_ZIP_MARK_NOT_EXISTS = new ErrorCode(1_004_020_003, "zip压缩包 - 标记记录不存在");



    // ========== 用户题库 1_004_021_001 ==========
    ErrorCode PAPER_ANSWER_NOT_EXISTS = new ErrorCode(1_004_021_001, "用户试卷答题记录不存在");
    ErrorCode PAPER_NOT_EXISTS = new ErrorCode(1_004_021_002, "用户交卷记录不存在");

}
