package cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 分销用户新增/修改 Request VO")
@Data
public class SwapAffiliateUserSaveReqVO {

    @Schema(description = "分销用户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "11825")
    @NotNull(message = "分销用户编号不能为空")
    private Long userId;

    @Schema(description = "推广员编号", example = "29339")
    private Long bindUserId;

    @Schema(description = "站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "5773")
    private Long siteId;

}