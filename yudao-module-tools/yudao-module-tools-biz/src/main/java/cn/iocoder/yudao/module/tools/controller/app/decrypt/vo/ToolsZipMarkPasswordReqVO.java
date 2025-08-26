package cn.iocoder.yudao.module.tools.controller.app.decrypt.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - zip压缩包 - 密码列表新增/修改 Request VO")
@Data
public class ToolsZipMarkPasswordReqVO {

    @Schema(description = "索引id", requiredMode = Schema.RequiredMode.REQUIRED, example = "19172")
    @NotNull
    private Long id;

    @Schema(description = "密码是否有效", requiredMode = Schema.RequiredMode.REQUIRED, example = "11582")
    @NotNull(message = "密码是否有效")
    private Boolean type;

    @Schema(description = "理由", requiredMode = Schema.RequiredMode.REQUIRED)
    private String reason;

}