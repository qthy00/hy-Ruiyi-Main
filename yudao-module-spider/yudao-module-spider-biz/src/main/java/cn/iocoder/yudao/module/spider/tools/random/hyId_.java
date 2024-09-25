package cn.iocoder.yudao.module.system.tools.random;


import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * 基于雪花算法，二开分布式id生成
 * 1：存储数据库时使用大整数类型，提升效率
 * 2：已对时钟回拨异常进行处理，如果5毫秒内，则进行等待。
 * 3：使用时，建议一次性生成100个id，传递给Redis逐条使用， 使用完毕后，再调用生成
 */

public class hyId_ implements Serializable {

    /**
     * 调用示例
     *
     * @param args
     */
    public static void main(String[] args) {
        hyId_ snowflake = new hyId_(0, 0);
        for (int i = 0; i < 20; i++) {
            System.out.println(snowflake.GetId());
        }
    }


    /**
     * 这是为实现 Serializable 接口的类提供的序列化版本号，用于反序列化时验证版本一致性。
     * 虽然在这个类中没有直接使用序列化，但通常还是会加上这个字段作为标识。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 起始时间戳
     * 默认为 2022 年 11 月 15 日  13时 8分 8秒
     * 1668488888L
     */
    private final long START_TIMESTAMP;

    /**
     * 数据标识占用位数
     * workerId、datacenterId、sequence 总共 5+5+12=22 位。
     */
    private final long WORKERID_BIT = 5L;
    /**
     * 数据中心占用位数
     */
    private final long DATACENTER_BIT = 5L;
    /**
     * 序列号占用的位数
     */
    private final long SEQUENCE_BIT = 12L;

    /**
     * 最大支持机器节点数 0~31（即最多支持 32 台机器）
     */
    private final long MAX_WORKERID = -1L ^ (-1L << WORKERID_BIT);
    /**
     * 最大支持数据中心节点数 0~31（最多支持 32 个数据中心）
     */
    private final long MAX_DATACENTER = -1L ^ (-1L << DATACENTER_BIT);
    /**
     * 最大支持序列号 12位 0~4095（最多支持每毫秒生成 4096 个不同的 ID）
     */
    private final long MAX_SEQUENCE = -1L ^ (-1L << SEQUENCE_BIT);

    /**
     * 这些是位移值，用于拼接各个部分的 ID。
     * 通过位移操作将不同部分的值放到合适的位置。顺序为：时间戳 > 数据中心 ID > 机器 ID > 序列号。
     */
    private final long WORKERID_LEFT_SHIFT = SEQUENCE_BIT;
    private final long DATACENTER_LEFT_SHIFT = SEQUENCE_BIT + WORKERID_BIT;
    private final long TIMESTAMP_LEFT_SHIFT = SEQUENCE_BIT + WORKERID_BIT + DATACENTER_BIT;

    /**
     * workerId 和 datacenterId 分别表示机器标识和数据中心标识。
     * sequence 是序列号，每毫秒的初始值为 0，当同一毫秒内生成多个 ID 时，sequence 会递增
     */
    private final long workerId;
    private final long datacenterId;
    private long sequence = 0L;

    /**
     * 记录上一次生成 ID 的时间戳，用于判断当前时间戳是否与上次相同。
     * 如果相同，则需要递增序列号；如果不同，则重置序列号。
     */
    private long lastTimestamp = -1L;

    /**
     * 默认构造方法，接受 workerId 和 datacenterId，调用了另一个构造函数。
     * 传入 null 表示使用默认的开始时间戳。
     *
     * @param workerId
     * @param datacenterId
     */
    public hyId_(long workerId, long datacenterId) {
        this(null, workerId, datacenterId);
    }

    /**
     * 这是构造方法，允许用户传入一个自定义的时间戳（localDateTime），用于生成 ID 的基准时间。
     * 如果传入 null，则使用默认的时间戳 1668488888L。同时，它会验证 workerId 和 datacenterId 是否超出范围。
     *
     * @param localDateTime
     * @param workerId
     * @param datacenterId
     */
    public hyId_(LocalDateTime localDateTime, long workerId, long datacenterId) {
        if (localDateTime == null) {
            //2022-11-15 13:8:8 北京时间（好游科技 成立时间）
            this.START_TIMESTAMP = 1668488888L;
        } else {
            this.START_TIMESTAMP = localDateTime.toEpochSecond(ZoneOffset.of("+8"));
        }
        if (workerId > MAX_WORKERID || workerId < 0) {
            throw new IllegalArgumentException("workerId 不能大于 MAX_WORKERID 或小于 0");
        }
        if (datacenterId > MAX_DATACENTER || datacenterId < 0) {
            throw new IllegalArgumentException("datacenterId 不能大于 MAX_DATACENTER 或小于 0");
        }

        this.workerId = workerId;
        this.datacenterId = datacenterId;
    }

    /**
     * 这是生成 ID 的核心方法。
     * 1：获取当前时间戳（毫秒级别）。
     * 2：检查当前时间戳是否小于上一次生成 ID 的时间戳。如果是，抛出异常（时钟回拨了）。
     * 3：如果当前时间戳与上一次相同，递增序列号。如果序列号超过最大值 MAX_SEQUENCE，获取下一个毫秒的时间戳。
     * 4：拼接时间戳、数据中心 ID、机器 ID 和序列号，生成最终的 64 位 ID。
     * 5：时间戳减去 START_TIMESTAMP，确保生成的 ID 是从基准时间开始计算的。
     *
     * @return long:id
     */
    public synchronized long GetId() {
        long currentTimestamp = getCurrentTimestamp();

        // 如果当前时间小于上次生成ID的时间戳，说明发生了时钟倒退
        if (currentTimestamp < lastTimestamp) {
//            throw new IllegalArgumentException("时钟倒退了。拒绝生成ID。");

            // 自动处理时钟倒退问题，等待时钟恢复到上一次时间戳之后
            long offset = lastTimestamp - currentTimestamp;
            if (offset <= 5) {
                // 如果时钟回退幅度小于等于5毫秒，等待对应时间
                try {
                    Thread.sleep(offset);
                    currentTimestamp = getCurrentTimestamp();
                    // 此时获取的时间戳应该已恢复正常
                    if (currentTimestamp < lastTimestamp) {
                        // 如果仍然小于，继续处理
                        throw new IllegalStateException("时钟恢复失败，生成ID失败。");
                    }
                } catch (InterruptedException e) {
                    throw new RuntimeException("时钟等待被中断", e);
                }
            } else {
                // 如果回退时间超过5毫秒，记录错误并返回特殊标志或进行其他处理
                throw new IllegalStateException("时钟倒退过大，无法处理。");
            }

        }


        // 正常情况下的逻辑
        if (currentTimestamp == lastTimestamp) {
            sequence = (sequence + 1) & MAX_SEQUENCE;
            // 毫秒内序列溢出就取新的时间戳
            if (sequence == 0L) {
                currentTimestamp = getNextTimestamp(lastTimestamp);
            }
        } else {
            //不同毫秒内，序列号置为0L
            sequence = 0L;
        }

        //更新上次生成ID的时间截
        lastTimestamp = currentTimestamp;

        //移位并通过或运算拼到一起组成64位的ID
        return  // 将时间戳放在最高位。
                ((currentTimestamp - START_TIMESTAMP) << TIMESTAMP_LEFT_SHIFT)
                        // 将数据中心 ID 放在中间位。
                        | (datacenterId << DATACENTER_LEFT_SHIFT)
                        // 将机器 ID 放在中间位。
                        | (workerId << WORKERID_LEFT_SHIFT)
                        // 序列号位放在最低位。
                        | sequence;

    }

    /**
     * 获取字符串类型的下一个ID
     *
     * @return String:id
     */
    public String nextStringId() {
        return Long.toString(GetId());
    }

    /**
     * 获取当前的系统时间戳，使用的是东八区时间（北京时间）。
     *
     * @return 时间戳
     */
    private long getCurrentTimestamp() {
        return LocalDateTime.now().toEpochSecond(ZoneOffset.of("+8"));
    }

    /**
     * 如果序列号用完，阻塞到下一个毫秒，直到获得新的时间戳
     *
     * @param lastTimestamp 上一次生成ID的时间戳
     * @return 下一个时间戳
     */
    private long getNextTimestamp(long lastTimestamp) {
        long timestamp = getCurrentTimestamp();
        while (timestamp <= lastTimestamp) {
            timestamp = getCurrentTimestamp();
        }
        return timestamp;
    }

    /**
     * 根据ID获取工作机器ID
     *
     * @param id 生成的ID
     * @return 工作机器标识
     */
    public long getWorkerId(long id) {
        return id >> WORKERID_LEFT_SHIFT & ~(-1L << WORKERID_BIT);
    }

    /**
     * 根据ID获取数据中心ID
     *
     * @param id 生成的ID
     * @return 数据中心ID
     */
    public long getDataCenterId(long id) {
        return id >> DATACENTER_LEFT_SHIFT & ~(-1L << DATACENTER_BIT);
    }


}
