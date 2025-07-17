package cn.iocoder.yudao.module.swap.dal.redis;

/**
 * @author Lilia
 * @Description  交易 Redis Key 枚举类
 * @date 2025/7/14 17:43
 **/
public interface RedisKeyConstants {

    /**
     * 交易序号的缓存
     *
     * KEY 格式：swap_no:{prefix}
     * VALUE 数据格式：编号自增
     */
    String SWAP_NO = "swap_no:";

}
