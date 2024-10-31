package cn.iocoder.yudao.module.cms.dal.dataobject.infohardwarecpu;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.math.BigDecimal;
import java.math.BigDecimal;
import java.math.BigDecimal;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * CPU信息 DO
 *
 * @author 叶福东
 */
@TableName("cms_info_hardware_cpu")
@KeySequence("cms_info_hardware_cpu_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InfoHardwareCpuDO extends BaseDO {

    /**
     * 索引id
     */
    @TableId
    private Integer id;
    /**
     * 硬件型号
     */
    private String deviceId;
    /**
     * 品牌
     *
     * 枚举 {@link TODO cms_hardware_cpu_brand 对应的类}
     */
    private Integer brand;
    /**
     * 系列
     *
     * 枚举 {@link TODO cms_hardware_cpu_series 对应的类}
     */
    private Integer series;
    /**
     * 上市时间
     */
    private LocalDateTime marketTime;
    /**
     * 发售价
     */
    private BigDecimal price;
    /**
     * 综合评分
     */
    private Integer score;
    /**
     * 单核分
     */
    private Integer sScore;
    /**
     * 多核分
     */
    private Integer mScore;
    /**
     * 当前底价
     */
    private BigDecimal minPrice;
    /**
     * 历史底价
     */
    private BigDecimal hMinPrice;
    /**
     * 主频
     */
    private BigDecimal frequency;
    /**
     * 睿频
     */
    private BigDecimal aFrequency;
    /**
     * 核心数
     */
    private Short coreNum;
    /**
     * 线程数
     */
    private Short threaNum;
    /**
     * 核心代号
     *
     * 枚举 {@link TODO cms_hardware_cpu_core 对应的类}
     */
    private Integer coreCode;
    /**
     * 插槽类型
     *
     * 枚举 {@link TODO cms_hardware_cpu_slot 对应的类}
     */
    private Integer slotType;
    /**
     * 制程
     */
    private Short process;
    /**
     * 正常功耗
     */
    private Short tdp;
    /**
     * 极限功耗
     */
    private Short mtp;
    /**
     * CPU配额
     */
    private Short maxCpu;
    /**
     * 总线规格
     */
    private String bus;
    /**
     * 封装大小
     */
    private String packageSize;
    /**
     * L2缓存
     */
    private Short l2;
    /**
     * L3缓存
     */
    private Short l3;
    /**
     * L4缓存
     */
    private Short l4;
    /**
     * 容许温度
     */
    private Short tcase;
    /**
     * 通道数
     */
    private Short memoryNum;
    /**
     * 极限容量
     */
    private String memoryMacCapacity;
    /**
     * 内存类型
     *
     * 枚举 {@link TODO cms_hardware_memory_type 对应的类}
     */
    private Integer memoryType;
    /**
     * 支持内存
     *
     * 枚举 {@link TODO cms_hardware_memory_frequency 对应的类}
     */
    private String memoryFrequency;
    /**
     * 内存描述
     */
    private String memoryOther;
    /**
     * 超线程
     *
     * 枚举 {@link TODO IsSupport 对应的类}
     */
    private Integer thread;
    /**
     * 虚拟化
     *
     * 枚举 {@link TODO IsSupport 对应的类}
     */
    private Integer vm;
    /**
     * 64位
     *
     * 枚举 {@link TODO IsSupport 对应的类}
     */
    private Integer bit64;
    /**
     * 指令集
     */
    private String iSet;
    /**
     * 其他描述
     */
    private String other;

}