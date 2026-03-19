package cn.iocoder.yudao.module.system.api.riskEvent;

import cn.iocoder.yudao.module.system.enums.riskEvent.UserRiskTypeEnum;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/5/22 17:04
 **/
@Data
public class UserRiskEventDTO {

    private Long id;
    /**
     * 所属用户ID
     */
    private Long userId;
    /**
     * 用户类型
     */
    private Integer userType;
    /**
     * 风险行为类型
     */
    private UserRiskTypeEnum riskType;
    /**
     * 详细描述
     */
    private String description;
    /**
     * 风险等级
     */
    private Integer riskLevel;
    /**
     * 来源 IP地址
     */
    private String ip;
    /**
     * UA字符串
     */
    private String userAgent;
}
