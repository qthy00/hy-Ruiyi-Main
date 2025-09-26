package cn.iocoder.yudao.module.activation.controller.admin.rule.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 激活码规则配置分页 Request VO")
@Data
public class ActivationRulePageReqVO extends PageParam {

    @Schema(description = "规则名称，例如：工具A激活码规则", example = "王五")
    private String name;

    @Schema(description = "用途标识，例如 tool、vip、coupon")
    private String purpose;

    @Schema(description = "状态：0=启用，1=关闭", example = "1")
    private Boolean status;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}