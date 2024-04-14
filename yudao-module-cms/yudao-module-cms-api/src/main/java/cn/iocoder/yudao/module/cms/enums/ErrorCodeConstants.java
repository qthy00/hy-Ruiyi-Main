package cn.iocoder.yudao.module.cms.enums;
import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * @author qthy-Lilia
 */
public interface ErrorCodeConstants {
    ErrorCode MODEL_RECORD_NOT_EXISTS = new ErrorCode(1101, "记录不存在");
    ErrorCode COLUMN_SETUP_NOT_EXISTS = new ErrorCode(1102, "栏目设置不存在");

    ErrorCode SITE_NOT_EXISTS = new ErrorCode(1103, "网站管理不存在");

    ErrorCode FRIEND_LINK_NOT_EXISTS = new ErrorCode(1104, "网站友链配置不存在");

    ErrorCode COMMENT_NOT_EXISTS = new ErrorCode(1105, "用户评论不存在");

    ErrorCode FEEDBACK_NOT_EXISTS = new ErrorCode(1106, "用户反馈不存在");

    // ========== 网站管理 - 站群 TODO 补充编号 ==========
    ErrorCode SETTINGS_WEBSITE_NOT_EXISTS = new ErrorCode(9001, "网站管理 - 站群不存在");
}
