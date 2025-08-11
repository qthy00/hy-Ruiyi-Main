package cn.iocoder.yudao.module.member.controller.admin.vip.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 会员VIP管理新增/修改 Request VO")
@Data
public class MemberVipSaveReqVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "8647")
    private Long id;

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "22717")
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @Schema(description = "VIP类型，字典设置", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "VIP类型，字典设置不能为空")
    private Integer type;

    @Schema(description = "状态（0-正常 1-停用）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态（0-正常 1-停用）不能为空")
    private Boolean status;

    @Schema(description = "有效期开始时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "有效期开始时间不能为空")
    private LocalDateTime startTime;

    @Schema(description = "有效期结束时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "有效期结束时间不能为空")
    private LocalDateTime endTime;

    @Schema(description = "备注", example = "随便")
    private String remark;

}