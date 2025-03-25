package cn.iocoder.yudao.module.statistic.dal.dataobject.ad;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 广告小时点击 DO
 *
 * @author Lilia
 */
@TableName("cms_ad_hour_stat")
@KeySequence("cms_ad_hour_stat_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdHourStatDO extends BaseDO {

    /**
     * ID
     */
    @TableId(value = "stat_id", type = IdType.AUTO)
    private Long statId;
    /**
     * 所属站点ID
     */
    private Long siteId;
    /**
     * 统计周期，格式：yyyyMMddHH
     */
    private String hour;
    /**
     * 广告ID
     */
    private Long advertisementId;
    /**
     * 点击量
     */
    private Long click;
    /**
     * 浏览量
     */
    private Long view;
    /**
     * 广告名称
     */
    @TableField(exist = false)
    private String adName;

}