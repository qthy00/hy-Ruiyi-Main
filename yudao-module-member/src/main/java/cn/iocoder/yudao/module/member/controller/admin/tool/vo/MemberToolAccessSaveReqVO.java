package cn.iocoder.yudao.module.member.controller.admin.tool.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 用户工具访问记录新增/修改 Request VO")
@Data
public class MemberToolAccessSaveReqVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "17331")
    private Long id;

    @Schema(description = "站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "20719")
    @NotNull(message = "站点ID不能为空")
    private Long siteId;

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "6307")
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @Schema(description = "工具ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "5015")
    @NotNull(message = "工具ID不能为空")
    private Long toolId;

    @Schema(description = "权限类型：lifetime, subscription, count, trial", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotEmpty(message = "权限类型：lifetime, subscription, count, trial不能为空")
    private String accessType;

    @Schema(description = "剩余次数", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "剩余次数不能为空")
    private Integer remainingUses;

    @Schema(description = "到期时间")
    private LocalDateTime expiredAt;

}