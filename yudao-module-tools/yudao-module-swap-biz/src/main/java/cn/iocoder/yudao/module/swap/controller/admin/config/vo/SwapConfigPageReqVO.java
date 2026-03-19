package cn.iocoder.yudao.module.swap.controller.admin.config.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 交易中心配置分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class SwapConfigPageReqVO extends PageParam {

    @Schema(description = "站点ID", example = "28992")
    private Long siteId;

    @Schema(description = "是否启用分佣")
    private Boolean brokerageEnabled;

    @Schema(description = "分佣模式：1-人人分销 2-指定分销")
    private Integer brokerageEnabledCondition;

    @Schema(description = "分销关系绑定模式: 1-没有推广人，2-新用户, 3-扫码覆盖")
    private Integer brokerageBindMode;

    @Schema(description = "分销海报图地址数组")
    private List<String> brokeragePosterUrls;

    @Schema(description = "一级返佣比例")
    private Integer brokerageFirstPercent;

    @Schema(description = "二级返佣比例")
    private Integer brokerageSecondPercent;

    @Schema(description = "用户提现最低金额", example = "31616")
    private Integer brokerageWithdrawMinPrice;

    @Schema(description = "提现手续费百分比")
    private Integer brokerageWithdrawFeePercent;

    @Schema(description = "佣金冻结时间(天)")
    private Integer brokerageFrozenDays;

    @Schema(description = "提现方式：1-钱包；2-银行卡；3-微信；4-支付宝")
    private List<Integer> brokerageWithdrawTypes;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}