package cn.iocoder.yudao.module.activation.controller.admin.rule.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 激活码规则配置 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ActivationRuleListRespVO extends ActivationRuleBaseVO{

    @Schema(description = "对应商品名", example = "29931")
    @ExcelProperty("对应商品名")
    private List<String> dataNames;

}
