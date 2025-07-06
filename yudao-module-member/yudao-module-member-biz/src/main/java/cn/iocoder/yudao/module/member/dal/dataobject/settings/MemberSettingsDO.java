package cn.iocoder.yudao.module.member.dal.dataobject.settings;

import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 会员设置配置 DO
 *
 * @author Lilia
 */
@TableName(value = "member_settings", autoResultMap = true)
@KeySequence("member_settings_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberSettingsDO extends BaseDO {

    /**
     * 索引ID
     */
    @TableId
    private Long id;
    /**
     * 用户ID
     */
    private Long userId;
    private Long siteId;
    /**
     * 是否启用通知
     */
    private Boolean enabled;
    /**
     * 是否接收系统通知
     */
    private Boolean systemNotify;
    /**
     * 是否接收服务通知
     */
    private Boolean serviceNotify;
    /**
     * 是否接收活动通知
     */
    private Boolean activityNotify;

    /**
     * 是否接收安全通知
     */
    private Boolean securityNotify;
    /**
     * 是否通过邮件通知
     */
    private Boolean viaEmail;
    /**
     * 是否通过短信通知
     */
    private Boolean viaSms;
    /**
     * 是否站内通知
     */
    private Boolean viaSite;
    /**
     * 是否开启个性化推荐
     */
    private Boolean recommendation;
    /**
     * 是否开启数据共享
     */
    private Boolean dataSharing;
    /**
     * 是否开启位置追踪
     */
    private Boolean locationTracking;
    /**
     * 是否开启行为分析
     */
    private Boolean behaviouralAnalysis;
    /**
     * 是否开启设备管理
     */
    private Boolean deviceManagement;
    /**
     * 是否开启两步验证
     */
    private Boolean twoFactor;
    /**
     * 个人信息可见性
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Boolean> infoVisibility;
    /**
     * 动态内容可见性
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Boolean> activityVisibility;

}