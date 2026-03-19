package cn.iocoder.yudao.module.statistic.dal.dataobject.siteVisitLog;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 站点浏览日志 DO
 *
 * @author Lilia
 */
@TableName("cms_site_visit_log")
@KeySequence("cms_site_visit_log_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsSiteVisitLogDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId(value = "log_id", type = IdType.INPUT)
    private Long logId;
    /**
     * 站点ID
     */
    private Long siteId;
    /**
     * 栏目ID
     */
    private Long catalogId;
    /**
     * 内容ID
     */
    private Long contentId;
    /**
     * 请求域
     */
    private String host;
    /**
     * 请求地址
     */
    private String uri;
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
     * 发生时间
     */
    private LocalDateTime evtTime;

    /**
     * 屏幕分辨率：宽
     */
    private Integer screenWidth;

    /**
     * 屏幕分辨率：高
     */
    private Integer screenHeight;

    /**
     * 色彩深度
     */
    private Integer colorDepth;

    /**
     * 是否允许cookie
     */
    private Integer cookieEnabled;

    /**
     * 是否允许java
     */
    private Integer javaEnabled;

    /**
     * 访问时长，单位：秒
     */
    private Integer visitTime;

    /**
     * 访客唯一标识
     */
    private String uuid;


}