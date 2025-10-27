package cn.iocoder.yudao.module.activation.controller.app.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "用户App - 激活记录 Response VO")
@Data
@ExcelIgnoreUnannotated
public class AppActivationCodeRespVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "17610")
    private Long id;

    @Schema(description = "激活码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private String codeStatus;

    @Schema(description = "激活时间")
    private LocalDateTime activatedTime;

    @Schema(description = "激活商品")
    private Long dataId;

    @Schema(description = "激活的商品名称")
    private String dataName;

    @Schema(description = "激活的商品其他补充信息")
    private String dataInfo;

    @Schema(description = "激活的商品Logo")
    private String dataLogo;

}
