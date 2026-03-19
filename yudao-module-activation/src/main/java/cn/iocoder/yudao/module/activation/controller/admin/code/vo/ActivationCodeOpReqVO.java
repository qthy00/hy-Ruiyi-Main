package cn.iocoder.yudao.module.activation.controller.admin.code.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 激活码主新增/修改 Request VO")
@Data
public class ActivationCodeOpReqVO {

    @Schema(description = "索引ID集", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "索引ID不能为空")
    private List<Long> ids;


    @Schema(description = "是否冻结", requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean isFrozen;

}