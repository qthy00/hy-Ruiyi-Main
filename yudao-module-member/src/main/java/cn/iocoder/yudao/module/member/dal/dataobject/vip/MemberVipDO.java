package cn.iocoder.yudao.module.member.dal.dataobject.vip;

import lombok.*;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 会员VIP管理 DO
 *
 * @author Lilia
 */
@TableName("member_vip")
@KeySequence("member_vip_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberVipDO extends BaseDO {

    /**
     * 主键
     */
    @TableId
    private Long id;
    /**
     * 用户ID
     */
    private Long userId;
    /**
     * VIP类型，字典设置
     */
    private Long type;
    /**
     * 状态（0-正常 1-停用）
     */
    private Integer status;
    /**
     * 有效期开始时间
     */
    private LocalDateTime startTime;
    /**
     * 有效期结束时间
     */
    private LocalDateTime endTime;
    /**
     * 备注
     */
    private String remark;

}