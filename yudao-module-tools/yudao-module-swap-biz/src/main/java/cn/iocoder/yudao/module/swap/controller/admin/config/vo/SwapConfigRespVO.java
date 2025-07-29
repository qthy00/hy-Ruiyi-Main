package cn.iocoder.yudao.module.swap.controller.admin.config.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 交易中心配置 Response VO")
@Data
@ExcelIgnoreUnannotated
public class SwapConfigRespVO {

    @Schema(description = "自增主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "23901")
    @ExcelProperty("自增主键")
    private Long id;

    @Schema(description = "站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "28992")
    @ExcelProperty("站点ID")
    private Long siteId;

    @Schema(description = "是否启用分佣", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否启用分佣")
    private Boolean brokerageEnabled;

    @Schema(description = "分佣模式：1-人人分销 2-指定分销", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("分佣模式：1-人人分销 2-指定分销")
    private Integer brokerageEnabledCondition;

    @Schema(description = "分销关系绑定模式: 1-没有推广人，2-新用户, 3-扫码覆盖", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("分销关系绑定模式: 1-没有推广人，2-新用户, 3-扫码覆盖")
    private Integer brokerageBindMode;

    @Schema(description = "分销海报图地址数组")
    @ExcelProperty("分销海报图地址数组")
    private List<String> brokeragePosterUrls;

    @Schema(description = "一级返佣比例", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("一级返佣比例")
    private Integer brokerageFirstPercent;

    @Schema(description = "二级返佣比例", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("二级返佣比例")
    private Integer brokerageSecondPercent;

    @Schema(description = "用户提现最低金额", requiredMode = Schema.RequiredMode.REQUIRED, example = "31616")
    @ExcelProperty("用户提现最低金额")
    private Integer brokerageWithdrawMinPrice;

    @Schema(description = "提现手续费百分比", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("提现手续费百分比")
    private Integer brokerageWithdrawFeePercent;

    @Schema(description = "佣金冻结时间(天)", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("佣金冻结时间(天)")
    private Integer brokerageFrozenDays;

    @Schema(description = "提现方式：1-钱包；2-银行卡；3-微信；4-支付宝", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("提现方式：1-钱包；2-银行卡；3-微信；4-支付宝")
    private List<Integer> brokerageWithdrawTypes;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}