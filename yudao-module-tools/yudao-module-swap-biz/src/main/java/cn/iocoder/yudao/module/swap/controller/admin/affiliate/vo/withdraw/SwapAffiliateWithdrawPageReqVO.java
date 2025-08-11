package cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.withdraw;

import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 佣金提现分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class SwapAffiliateWithdrawPageReqVO extends PageParam {

    @Schema(description = "用户编号", example = "31016")
    private Long userId;

    @Schema(description = "站点ID", example = "18203")
    private Long siteId;

    @Schema(description = "提现类型：1-钱包；2-银行卡；3-微信；4-支付宝", example = "2")
    private Integer type;

    @Schema(description = "真实姓名", example = "王五")
    private String userName;

    @Schema(description = "账号")
    private String userAccount;

    @Schema(description = "银行名称", example = "王五")
    private String bankName;

    @Schema(description = "状态：0-审核中，10-审核通过 20-审核不通过；预留：11 - 提现成功；21-提现失败", example = "1")
    private Integer status;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}