package cn.iocoder.yudao.module.swap.controller.app.affiliate.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "用户APP - 分销用户新增 Request VO")
@Data
public class AppSwapAffiliateUserSaveReqVO {

    @Schema(description = "分销用户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "11825")
    private Long userId;

    @Schema(description = "推广员编号", example = "29339")
    @NotNull(message = "分销用户编号不能为空")
    private Long bindUserId;

    @Schema(description = "站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "5773")
    private Long siteId;

    @Schema(description = "产品series")
    @NotNull(message = "产品series不能为空")
    private Integer toolsSeries;

}