package cn.iocoder.yudao.module.swap.controller.admin.aftersalelog.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - Swap售后订单日志新增/修改 Request VO")
@Data
public class SwapAfterSaleLogSaveReqVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "10844")
    private Long id;

    @Schema(description = "用户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "15827")
    @NotNull(message = "用户编号不能为空")
    private Long userId;

    @Schema(description = "用户类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "用户类型不能为空")
    private Integer userType;

    @Schema(description = "售后编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "7222")
    @NotNull(message = "售后编号不能为空")
    private Long afterSaleId;

    @Schema(description = "售后状态（之前）", example = "2")
    private Integer beforeStatus;

    @Schema(description = "售后状态（之后）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "售后状态（之后）不能为空")
    private Integer afterStatus;

    @Schema(description = "操作类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "操作类型不能为空")
    private Integer operateType;

    @Schema(description = "操作明细", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "操作明细不能为空")
    private String content;

}