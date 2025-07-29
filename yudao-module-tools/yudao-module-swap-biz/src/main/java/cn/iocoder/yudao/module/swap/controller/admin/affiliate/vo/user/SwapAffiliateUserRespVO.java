package cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 分销用户 Response VO")
@Data
@ExcelIgnoreUnannotated
public class SwapAffiliateUserRespVO {

    @Schema(description = "用户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "11825")
    @ExcelProperty("用户编号")
    private Long id;

    @Schema(description = "推广员编号", example = "29339")
    @ExcelProperty("推广员编号")
    private Long bindUserId;

    @Schema(description = "推广员绑定时间")
    @ExcelProperty("推广员绑定时间")
    private LocalDateTime bindUserTime;

    @Schema(description = "是否成为推广员", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否成为推广员")
    private Boolean brokerageEnabled;

    @Schema(description = "成为分销员时间")
    @ExcelProperty("成为分销员时间")
    private LocalDateTime brokerageTime;

    @Schema(description = "可用佣金", requiredMode = Schema.RequiredMode.REQUIRED, example = "21156")
    @ExcelProperty("可用佣金")
    private Integer brokeragePrice;

    @Schema(description = "冻结佣金", requiredMode = Schema.RequiredMode.REQUIRED, example = "10574")
    @ExcelProperty("冻结佣金")
    private Integer frozenPrice;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "5773")
    @ExcelProperty("站点ID")
    private Long siteId;

}