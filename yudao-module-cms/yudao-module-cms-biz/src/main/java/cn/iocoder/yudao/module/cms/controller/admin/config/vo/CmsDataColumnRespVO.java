package cn.iocoder.yudao.module.cms.controller.admin.config.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;
/**
 * @author Lilia
 * @Description
 * @date 2024/4/19 23:28
 **/
@Schema(description = "CMS - 数据表字段定义 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsDataColumnRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "26905")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "表编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "13931")
    @ExcelProperty("表编号")
    private Long tableId;

    @Schema(description = "字段名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @ExcelProperty("字段名")
    private String columnName;

    @Schema(description = "字段类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("字段类型")
    private String dataType;

    @Schema(description = "字段描述", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("字段描述")
    private String columnComment;

    @Schema(description = "是否允许为空", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否允许为空")
    private Boolean nullable;

    @Schema(description = "是否主键", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否主键")
    private Boolean primaryKey;

    @Schema(description = "是否自增", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否自增")
    private Boolean autoIncrement;

    @Schema(description = "长度")
    @ExcelProperty("长度")
    private Long length;

    @Schema(description = "小数点")
    @ExcelProperty("小数点")
    private String precise;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}