package cn.iocoder.yudao.module.cms.enums;
import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * @author 好游-叶福东
 * @date 2024年04月16日 16:18
 *
 *  代码说明：
 *      1.异常处理，异常情况的合集
 *      2.
 */



public interface ErrorCodeConstants {
    ErrorCode MODEL_RECORD_NOT_EXISTS = new ErrorCode(1101, "记录不存在");

    //栏目设置相关
    ErrorCode COLUMN_MANAGER_NOT_EXISTS = new ErrorCode(1102, "栏目管理不存在");
    ErrorCode COLUMN_MANAGER_EXITS_CHILDREN = new ErrorCode(11021, "栏目存在子栏目管理，无法删除");
    ErrorCode COLUMN_MANAGER_PARENT_NOT_EXITS = new ErrorCode(11022,"父级栏目不存在");
    ErrorCode COLUMN_MANAGER_PARENT_ERROR = new ErrorCode(11023, "不能设置自己为父栏目管理");
    ErrorCode COLUMN_MANAGER_CLASS_NAME_DUPLICATE = new ErrorCode(11024, "已经存在该栏目名称的栏目");
    ErrorCode COLUMN_MANAGER_PARENT_IS_CHILD = new ErrorCode(11025, "不能设置自己的子栏目为父级");

    ErrorCode SITE_NOT_EXISTS = new ErrorCode(1103, "网站管理不存在");

    ErrorCode FRIEND_LINK_NOT_EXISTS = new ErrorCode(1104, "网站友链配置不存在");

    ErrorCode COMMENT_NOT_EXISTS = new ErrorCode(1105, "用户评论不存在");

    ErrorCode FEEDBACK_NOT_EXISTS = new ErrorCode(1106, "用户反馈不存在");

    ErrorCode CONFIG_NOT_EXISTS = new ErrorCode(1107, "网站基础设置不存在");

    // ========== 专区管理 TODO 补充编号 ==========
    ErrorCode INFO_ZONE_NOT_EXISTS = new ErrorCode(1200, "专区管理不存在");

    // ========== 软件类资讯表 - 正常信息 TODO 补充编号 ==========
    ErrorCode INFO_NEWS_SOFT_PUBLISH_NOT_EXISTS = new ErrorCode(1201, "软件类资讯表 - 正常信息不存在");

}
