package cn.iocoder.yudao.module.activation.dal.dataobject.log;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 激活码操作日志 DO
 *
 * @author Lilia
 */
@TableName("activation_log")
@KeySequence("activation_log_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActivationLogDO extends BaseDO {

    /**
     * 日志主键
     */
    @TableId
    private Long id;
    /**
     * 激活码ID
     */
    private Long codeId;
    /**
     * 激活用户id
     */
    private Long userId;
    /**
     * 工具id
     */
    private Long toolId;
    /**
     * 商户id
     */
    private Long merchantId;
    /**
     * 用户类型
     */
    private Integer userType;
    /**
     * 操作类型
     */
    private Integer action;
    /**
     * 操作详情（失败原因、系统提示等）
     */
    private String actionDetail;
    /**
     * 用户操作时的 IP 地址
     */
    private String ip;


}