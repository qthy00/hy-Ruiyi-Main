package cn.iocoder.yudao.module.search.controller.admin.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 索引模型字段 Response VO")
@Data
@ExcelIgnoreUnannotated
public class SearchIndexModelFieldRespVO {

    @Schema(description = "模型字段ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "10789")
    @ExcelProperty("模型字段ID")
    private Long id;

    @Schema(description = "所属模型ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "5441")
    @ExcelProperty("所属模型ID")
    private Long modelId;

    @Schema(description = "字段标签", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("字段标签")
    private String fieldLabel;

    @Schema(description = "字段名", requiredMode = Schema.RequiredMode.REQUIRED, example = "赵六")
    @ExcelProperty("字段名")
    private String fieldName;

    @Schema(description = "是否主键", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否主键")
    private String primaryKey;

    @Schema(description = "字段类型", example = "2")
    @ExcelProperty("字段类型")
    private String fieldType;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "备注", example = "你猜")
    @ExcelProperty("备注")
    private String remark;

}