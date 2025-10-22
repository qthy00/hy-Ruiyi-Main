package cn.iocoder.yudao.module.activation.controller.admin.rule.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 激活码规则配置 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ActivationRuleRespVO extends ActivationRuleBaseVO{

    @Schema(description = "对应工具ID，可为空，表示通用", example = "29931")
    @ExcelProperty("对应工具ID，可为空，表示通用")
    private List<Long> dataIds;

    @Schema(description = "归属部门ID", example = "29931")
    @ExcelProperty("对应工具ID")
    private Long deptId;
}
