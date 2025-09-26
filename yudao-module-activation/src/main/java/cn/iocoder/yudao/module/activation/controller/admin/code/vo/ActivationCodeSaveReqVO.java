package cn.iocoder.yudao.module.activation.controller.admin.code.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 激活码主新增/修改 Request VO")
@Data
public class ActivationCodeSaveReqVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "17610")
    private Long id;

    @Schema(description = "所属批次ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "15301")
    @NotNull(message = "所属批次ID不能为空")
    private Long batchId;

    @Schema(description = "激活码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "激活码不能为空")
    private String code;

    @Schema(description = "关联工具ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "30111")
    @NotNull(message = "关联工具ID不能为空")
    private Long toolId;

    @Schema(description = "状态：1=未使用，2=已使用，3=已过期，4=已作废", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态：1=未使用，2=已使用，3=已过期，4=已作废不能为空")
    private Integer status;

    @Schema(description = "激活时间")
    private LocalDateTime activatedTime;

    @Schema(description = "商户ID", example = "30648")
    private Long merchantId;

    @Schema(description = "使用人user_id")
    private Long activatedBy;

    @Schema(description = "销售渠道：1=官网，2=第三方平台A，3=第三方平台B，4=其他", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "销售渠道：1=官网，2=第三方平台A，3=第三方平台B，4=其他不能为空")
    private Integer salesChannel;

    @Schema(description = "销售价格", example = "31228")
    private BigDecimal soldPrice;

    @Schema(description = "销售时间")
    private LocalDateTime soldTime;

    @Schema(description = "激活码失效时间")
    private LocalDateTime expireTime;

}