package cn.iocoder.yudao.module.member.dal.dataobject.device;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 用户登录设备 DO
 *
 * @author Lilia
 */
@TableName("member_login_device")
@KeySequence("member_login_device_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceManagerDO extends BaseDO {

    /**
     * 索引ID
     */
    @TableId
    private Long id;
    /**
     * 所属用户ID
     */
    private Long userId;
    private Long siteId;
    /**
     * 唯一设备标识
     */
    private String deviceId;
    /**
     * UA 字符串
     */
    private String userAgent;
    /**
     * 操作系统
     */
    private String os;
    /**
     * 浏览器
     */
    private String browser;
    /**
     * IP地址
     */
    private String ip;
    /**
     * 是否信任设备
     */
    private Boolean trusted;
    /**
     * 最近登录时间
     */
    private LocalDateTime loginTime;

}