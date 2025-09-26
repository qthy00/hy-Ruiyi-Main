package cn.iocoder.yudao.module.activation.controller.admin.code.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import cn.idev.excel.annotation.*;

@Schema(description = "管理后台 - 激活码主 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ActivationCodeRespVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "17610")
    @ExcelProperty("索引ID")
    private Long id;

    @Schema(description = "所属批次ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "15301")
    @ExcelProperty("所属批次ID")
    private Long batchId;

    @Schema(description = "激活码", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("激活码")
    private String code;

    @Schema(description = "关联工具ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "30111")
    @ExcelProperty("关联工具ID")
    private Long toolId;

    @Schema(description = "状态：1=未使用，2=已使用，3=已过期，4=已作废", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("状态：1=未使用，2=已使用，3=已过期，4=已作废")
    private Integer status;

    @Schema(description = "激活时间")
    @ExcelProperty("激活时间")
    private LocalDateTime activatedTime;

    @Schema(description = "商户ID", example = "30648")
    @ExcelProperty("商户ID")
    private Long merchantId;

    @Schema(description = "使用人user_id")
    @ExcelProperty("使用人user_id")
    private Long activatedBy;

    @Schema(description = "销售渠道：1=官网，2=第三方平台A，3=第三方平台B，4=其他", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("销售渠道：1=官网，2=第三方平台A，3=第三方平台B，4=其他")
    private Integer salesChannel;

    @Schema(description = "销售价格", example = "31228")
    @ExcelProperty("销售价格")
    private BigDecimal soldPrice;

    @Schema(description = "销售时间")
    @ExcelProperty("销售时间")
    private LocalDateTime soldTime;

    @Schema(description = "激活码失效时间")
    @ExcelProperty("激活码失效时间")
    private LocalDateTime expireTime;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}