package cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.withdraw;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 佣金提现新增/修改 Request VO")
@Data
public class SwapAffiliateWithdrawSaveReqVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "25168")
    private Long id;

    @Schema(description = "用户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "31016")
    @NotNull(message = "用户编号不能为空")
    private Long userId;

    @Schema(description = "站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "18203")
    @NotNull(message = "站点ID不能为空")
    private Long siteId;

    @Schema(description = "提现金额", requiredMode = Schema.RequiredMode.REQUIRED, example = "29960")
    @NotNull(message = "提现金额不能为空")
    private Integer price;

    @Schema(description = "提现手续费", requiredMode = Schema.RequiredMode.REQUIRED, example = "29169")
    @NotNull(message = "提现手续费不能为空")
    private Integer feePrice;

    @Schema(description = "当前总佣金", requiredMode = Schema.RequiredMode.REQUIRED, example = "19669")
    @NotNull(message = "当前总佣金不能为空")
    private Integer totalPrice;

    @Schema(description = "提现类型：1-钱包；2-银行卡；3-微信；4-支付宝", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "提现类型：1-钱包；2-银行卡；3-微信；4-支付宝不能为空")
    private Integer type;

    @Schema(description = "真实姓名", example = "王五")
    private String name;

    @Schema(description = "账号")
    private String accountNo;

    @Schema(description = "银行名称", example = "王五")
    private String bankName;

    @Schema(description = "开户地址")
    private String bankAddress;

    @Schema(description = "收款码", example = "https://www.qthy.cc")
    private String accountQrCodeUrl;

    @Schema(description = "状态：0-审核中，10-审核通过 20-审核不通过；预留：11 - 提现成功；21-提现失败", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态：0-审核中，10-审核通过 20-审核不通过；预留：11 - 提现成功；21-提现失败不能为空")
    private Integer status;

    @Schema(description = "审核驳回原因", example = "不对")
    private String auditReason;

    @Schema(description = "审核时间")
    private LocalDateTime auditTime;

    @Schema(description = "备注", example = "你说的对")
    private String remark;

}