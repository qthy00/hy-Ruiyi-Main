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
    String MEMBER_USER = "cms:member:%s";
}
