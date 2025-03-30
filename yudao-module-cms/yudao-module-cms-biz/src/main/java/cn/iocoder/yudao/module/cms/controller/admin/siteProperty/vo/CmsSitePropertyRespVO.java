package cn.iocoder.yudao.module.cms.controller.admin.siteProperty.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 站点自定义属性 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsSitePropertyRespVO {

    @Schema(description = "属性ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "6868")
    @ExcelProperty("属性ID")
    private Long id;

    @Schema(description = "站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "32146")
    @ExcelProperty("站点ID")
    private Long siteId;

    @Schema(description = "属性值")
    private Long categoryId;

    @Schema(description = "属性名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "赵六")
    @ExcelProperty("属性名称")
    private String propName;

    @Schema(description = "属性编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("属性编码")
    private String propCode;

    @Schema(description = "属性值")
    @ExcelProperty("属性值")
    private String propValue;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "备注", example = "随便")
    @ExcelProperty("备注")
    private String remark;

}