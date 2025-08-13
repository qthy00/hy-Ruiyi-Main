package cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.withdraw;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 佣金提现 Response VO")
@Data
@ExcelIgnoreUnannotated
public class SwapAffiliateWithdrawRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "25168")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "用户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "31016")
    @ExcelProperty("用户编号")
    private Long userId;

    @Schema(description = "用户昵称", requiredMode = Schema.RequiredMode.REQUIRED, example = "好游")
    private String userNickname;

    @Schema(description = "站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "18203")
    @ExcelProperty("站点ID")
    private Long siteId;

    @Schema(description = "提现金额", requiredMode = Schema.RequiredMode.REQUIRED, example = "29960")
    @ExcelProperty("提现金额")
    private Integer price;

    @Schema(description = "提现手续费", requiredMode = Schema.RequiredMode.REQUIRED, example = "29169")
    @ExcelProperty("提现手续费")
    private Integer feePrice;

    @Schema(description = "当前总佣金", requiredMode = Schema.RequiredMode.REQUIRED, example = "19669")
    @ExcelProperty("当前总佣金")
    private Integer totalPrice;

    @Schema(description = "提现类型：1-钱包；2-银行卡；3-微信；4-支付宝", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("提现类型：1-钱包；2-银行卡；3-微信；4-支付宝")
    private Integer type;

    @Schema(description = "真实姓名", example = "王五")
    @ExcelProperty("真实姓名")
    private String userName;

    @Schema(description = "账号")
    @ExcelProperty("账号")
    private String userAccount;

    @Schema(description = "银行名称", example = "王五")
    @ExcelProperty("银行名称")
    private String bankName;

    @Schema(description = "开户地址")
    @ExcelProperty("开户地址")
    private String bankAddress;

    @Schema(description = "收款码", example = "https://www.qthy.cc")
    @ExcelProperty("收款码")
    private String qrCodeUrl;

    @Schema(description = "状态：0-审核中，10-审核通过 20-审核不通过；预留：11 - 提现成功；21-提现失败", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("状态：0-审核中，10-审核通过 20-审核不通过；预留：11 - 提现成功；21-提现失败")
    private Integer status;

    @Schema(description = "审核驳回原因", example = "不对")
    @ExcelProperty("审核驳回原因")
    private String auditReason;

    @Schema(description = "审核时间")
    @ExcelProperty("审核时间")
    private LocalDateTime auditTime;

    @Schema(description = "备注", example = "你说的对")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}