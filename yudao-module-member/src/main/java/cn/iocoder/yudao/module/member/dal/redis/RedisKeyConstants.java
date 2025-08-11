package cn.iocoder.yudao.module.member.dal.redis;

/**
 * @author Lilia
 * @Description MEMBER中使用的 Redis Key 枚举类
 * @date 2025/3/4 18:15
 **/
public interface RedisKeyConstants {

    /**
     * 会员信息缓存
     * KEY 格式：cms:member:{memberId}
     * VALUE 数据格式
     */
    String MEMBER_USER = "member:%s";

    /**
     * 会员登录失败计数
     * KEY 格式：member:login:fail:{userId}
     * VALUE 数据格式
     */
    String MEMBER_LOGIN_FAIL = "member:login:fail:%s";

    /**
     * 会员登录IP计数
     * KEY 格式：member:login:ip:{userId}
     * VALUE 数据格式
     */
    String MEMBER_LOGIN_IP = "member:login:ip:%s";


    /**
     * 会员点赞缓存
     * KEY 格式：member:like:{dataType}:{dataId}
     * VALUE 数据格式
     */
    String MEMBER_LIKE = "member:like:%s:%s";


    /**
     * 会员点赞防刷
     * KEY 格式：member:user_like:{userId}:{dataType}:{dataId}
     * VALUE 数据格式
     */
    String MEMBER_USER_LIKE = "member:user_like:%s:%s:%s";

    /**
     * 会员点赞榜
     * KEY 格式：member:like_rank:{dataType}
     * VALUE 数据格式
     */
    String MEMBER_LIKE_RANK = "member:like_rank:%s";

    /**
     * 会员工具使用权限
     * KEY 格式：member:tool_access:{userId}:{toolId}
     * VALUE 数据格式
     */
    String MEMBER_TOOL_ACCESS= "member:tool_access:%s:%s";
}
