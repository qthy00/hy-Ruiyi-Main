package cn.iocoder.yudao.module.swap.controller.admin.order.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - Swap交易订单分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class SwapOrderPageReqVO extends PageParam {

    @Schema(description = "订单流水号")
    private String no;

    @Schema(description = "订单类型", example = "1")
    private Integer type;

    @Schema(description = "用户编号", example = "13636")
    private Long userId;

    @Schema(description = "订单状态", example = "2")
    private Integer status;

    @Schema(description = "支付订单编号", example = "10517")
    private Long payOrderId;

    @Schema(description = "是否已支付：[0:未支付 1:已经支付过]", example = "2")
    private Boolean payStatus;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}