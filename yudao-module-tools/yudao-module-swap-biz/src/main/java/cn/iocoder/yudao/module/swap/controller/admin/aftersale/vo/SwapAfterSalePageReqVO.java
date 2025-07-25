package cn.iocoder.yudao.module.swap.controller.admin.aftersale.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 售后订单分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class SwapAfterSalePageReqVO extends PageParam {

    @Schema(description = "售后单号")
    private String no;

    @Schema(description = "售后类型", example = "2")
    private Integer type;

    @Schema(description = "售后状态", example = "2")
    private Integer status;

    @Schema(description = "用户编号", example = "17229")
    private Long userId;

    @Schema(description = "订单流水号")
    private String orderNo;

    @Schema(description = "商品名称", example = "芋艿")
    private String itemName;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}