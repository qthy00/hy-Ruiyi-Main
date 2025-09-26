package cn.iocoder.yudao.module.activation.controller.admin.code.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 激活码批次分页 Request VO")
@Data
public class ActivationCodeBatchPageReqVO extends PageParam {

    @Schema(description = "批次编号")
    private String batchNo;

    @Schema(description = "关联工具ID", example = "9887")
    private Long toolId;

    @Schema(description = "批次名称", example = "李四")
    private String name;

    @Schema(description = "批次描述", example = "你说的对")
    private String description;

    @Schema(description = "生成的激活码数量")
    private Integer quantity;

    @Schema(description = "已生成数量")
    private Integer generatedQuantity;

    @Schema(description = "已销售数量")
    private Integer soldQuantity;

    @Schema(description = "已激活数量")
    private Integer activatedQuantity;

    @Schema(description = "单个激活码价格", example = "3749")
    private BigDecimal price;

    @Schema(description = "激活码有效期（天）")
    private Integer validityDays;

    @Schema(description = "激活码有效期结束时间")
    private LocalDateTime validTo;

    @Schema(description = "激活码有效期起始时间")
    private LocalDateTime validFrom;

    @Schema(description = "状态：1=启用，0=禁用", example = "1")
    private Boolean status;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}