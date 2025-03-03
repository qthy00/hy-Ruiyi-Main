package cn.iocoder.yudao.module.cms.controller.admin.model.vo;

import cn.iocoder.yudao.module.cms.dal.dto.FieldOptions;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 内容模型字段 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsModelFieldRespVO {

    @Schema(description = "模型字段ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "18311")
    @ExcelProperty("模型字段ID")
    private Long id;

    @Schema(description = "所属模型ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "16640")
    @ExcelProperty("所属模型ID")
    private Long modelId;

    @Schema(description = "字段名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋艿")
    @ExcelProperty("字段名称")
    private String name;

    @Schema(description = "字段唯一标识编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("字段唯一标识编码")
    private String code;

    @Schema(description = "控件类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("控件类型")
    private String controlType;

    @Schema(description = "对应数据库表字段名", requiredMode = Schema.RequiredMode.REQUIRED, example = "赵六")
    @ExcelProperty("对应数据库表字段名")
    private String fieldName;

    @Schema(description = "对应数据库表字段类型", example = "1")
    @ExcelProperty("对应数据库表字段类型")
    private String fieldType;

    @Schema(description = "可选项配置")
    @ExcelProperty("可选项配置")
    private FieldOptions options;

    @Schema(description = "默认值")
    @ExcelProperty("默认值")
    private String defaultValue;

    @Schema(description = "备注", example = "你猜")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "排序字段")
    @ExcelProperty("排序字段")
    private Long sortFlag;

    @Schema(description = "校验规则")
    @ExcelProperty("校验规则")
    private List<Map<String, Object>> validations;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "属性值", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("属性值")
    private String value;

}