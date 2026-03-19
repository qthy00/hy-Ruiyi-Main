package cn.iocoder.yudao.module.activation.controller.admin.rule.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 激活码规则精简列表 Response VO")
@Data
public class ActivationRuleSimpleRespVO {

    @Schema(description = "索引ID")
    private Long id;

    @Schema(description = "套餐名")
    private String name;

}
