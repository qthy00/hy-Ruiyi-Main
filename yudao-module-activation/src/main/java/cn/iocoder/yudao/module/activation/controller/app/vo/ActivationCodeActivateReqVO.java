package cn.iocoder.yudao.module.activation.controller.app.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/10/27 15:44
 **/
@Schema(description = "用户APP - 激活码激活 Request VO")
@Data
public class ActivationCodeActivateReqVO {

    @Schema(description = "激活码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "激活码不能为空")
    private String code;

    @Schema(description = "待激活产品ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "待激活产品ID")
    private Long dataId;

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;


}
