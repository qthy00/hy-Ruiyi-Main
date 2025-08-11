package cn.iocoder.yudao.module.member.dal.dataobject.vip;

import cn.iocoder.yudao.framework.mybatis.core.type.LongListTypeHandler;
import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 会员VIP类型 DO
 *
 * @author Lilia
 */
@TableName(value = "member_vip_type", autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberVipTypeDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * VIP名称
     */
    private String name;
    /**
     * 有效天数
     */
    private Integer durationDays;
    /**
     * VIP费用
     */
    private BigDecimal price;
    /**
     * 权限列表，JSON格式，包含功能权限标识
     */
    @TableField(typeHandler = LongListTypeHandler.class)
    private Map<String, Object> permissions;
    /**
     * 状态
     */
    private Integer status;
    /**
     * 排序权重
     */
    private Integer sort;
    /**
     * 备注
     */
    private String remark;

    private Long siteId;

}