package cn.iocoder.yudao.module.system.controller.admin.riskEvent.vo;

import cn.iocoder.yudao.module.system.enums.riskEvent.UserRiskTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 用户风险行为新增/修改 Request VO")
@Data
public class UserRiskEventSaveReqVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "10534")
    private Long id;

    @Schema(description = "所属用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "25655")
    @NotNull(message = "所属用户ID不能为空")
    private Long userId;

    @Schema(description = "用户类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "用户类型不能为空")
    private Integer userType;

    @Schema(description = "风险行为类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotEmpty(message = "风险行为类型不能为空")
    private UserRiskTypeEnum riskType;

    @Schema(description = "详细描述", example = "你猜")
    private String description;

    @Schema(description = "风险等级", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer riskLevel;

    @Schema(description = "来源 IP地址", requiredMode = Schema.RequiredMode.REQUIRED)
    private String ip;

    @Schema(description = "UA字符串", requiredMode = Schema.RequiredMode.REQUIRED)
    private String userAgent;

}