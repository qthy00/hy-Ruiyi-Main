package cn.iocoder.yudao.module.activation.controller.admin.code.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 激活码主分页 Request VO")
@Data
public class ActivationCodePageReqVO extends PageParam {

    @Schema(description = "所属批次ID", example = "15301")
    private Long batchId;

    @Schema(description = "激活码")
    private String code;

    @Schema(description = "关联工具ID", example = "30111")
    private Long toolId;

    @Schema(description = "状态：1=未使用，2=已使用，3=已过期，4=已作废", example = "1")
    private Integer status;

    @Schema(description = "激活时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] activatedTime;

    @Schema(description = "商户ID", example = "30648")
    private Long merchantId;

    @Schema(description = "使用人user_id")
    private Long activatedBy;

    @Schema(description = "销售渠道：1=官网，2=第三方平台A，3=第三方平台B，4=其他")
    private Integer salesChannel;

    @Schema(description = "销售价格", example = "31228")
    private BigDecimal soldPrice;

    @Schema(description = "销售时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] soldTime;

    @Schema(description = "激活码失效时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] expireTime;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}