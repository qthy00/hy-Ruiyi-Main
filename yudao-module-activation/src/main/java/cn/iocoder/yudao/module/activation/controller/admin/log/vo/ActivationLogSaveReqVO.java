package cn.iocoder.yudao.module.activation.controller.admin.log.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 激活码操作日志新增/修改 Request VO")
@Data
public class ActivationLogSaveReqVO {

    @Schema(description = "日志主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "19741")
    private Long id;

    @Schema(description = "激活码ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "4858")
    @NotNull(message = "激活码ID不能为空")
    private Long codeId;

    @Schema(description = "激活用户id", requiredMode = Schema.RequiredMode.REQUIRED, example = "32")
    @NotNull(message = "激活用户id不能为空")
    private Long userId;

    @Schema(description = "工具id", requiredMode = Schema.RequiredMode.REQUIRED, example = "9070")
    @NotNull(message = "工具id不能为空")
    private Long toolId;

    @Schema(description = "商户id", requiredMode = Schema.RequiredMode.REQUIRED, example = "5170")
    @NotNull(message = "商户id不能为空")
    private Long merchantId;

    @Schema(description = "用户类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "用户类型不能为空")
    private Integer userType;

    @Schema(description = "操作类型", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "操作类型不能为空")
    private Integer action;

    @Schema(description = "操作详情（失败原因、系统提示等）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "操作详情（失败原因、系统提示等）不能为空")
    private String actionDetail;

    @Schema(description = "用户操作时的 IP 地址")
    private String ip;

}