package cn.iocoder.yudao.module.statistic.dal.dataobject.ad;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 广告点击日志 DO
 *
 * @author Lilia
 */
@TableName("cms_ad_click_log")
@KeySequence("cms_ad_click_log_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdClickLogDO extends BaseDO {

    /**
     * ID
     */
    @TableId(value = "log_id", type = IdType.AUTO)
    private Long logId;
    /**
     * 所属站点ID
     */
    private Long siteId;
    /**
     * 广告ID
     */
    private Long adId;
    /**
     * 广告名称
     */
    @TableField(exist = false)
    private String adName;
    /**
     * 请求域
     */
    private String host;
    /**
     * IP地址
     */
    private String ip;
    /**
     * IP所属地区
     */
    private String address;
    /**
     * 来源地址
     */
    private String referer;
    /**
     * 浏览器类型
     */
    private String browser;
    /**
     * UserAgent
     */
    private String userAgent;
    /**
     * 操作系统
     */
    private String os;
    /**
     * 设备类型
     */
    private String deviceType;
    /**
     * 语言
     */
    private String locale;
    /**
     * 事件发生时间
     */
    private LocalDateTime evtTime;

}