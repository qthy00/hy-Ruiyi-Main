package cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.record;

import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 佣金记录分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class SwapAffiliateRecordPageReqVO extends PageParam {

    @Schema(description = "用户编号", example = "30398")
    private Long userId;

    @Schema(description = "站点ID", example = "9995")
    private Long siteId;

    @Schema(description = "业务类型：1-订单，2-提现", example = "2")
    private Integer bizType;

    @Schema(description = "状态：0-待结算，1-已结算，2-已取消", example = "2")
    private Integer status;

    @Schema(description = "来源用户等级")
    private Integer sourceUserLevel;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}