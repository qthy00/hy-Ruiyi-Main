package cn.iocoder.yudao.module.cms.controller.admin.subject.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import com.alibaba.excel.annotation.*;
/**
 * @author Lilia
 * @Description
 * @date 2024-05-31 17:04
 **/
@Schema(description = "管理后台 - 科目 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsSubjectRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "19160")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "科目名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @ExcelProperty("科目名")
    private String name;

    @Schema(description = "是否默认")
    private Integer isDefault;

    @Schema(description = "别名")
    private String aliasName;
}