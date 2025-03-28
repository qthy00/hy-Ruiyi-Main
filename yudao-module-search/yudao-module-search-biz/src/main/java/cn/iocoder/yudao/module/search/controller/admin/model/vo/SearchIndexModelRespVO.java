package cn.iocoder.yudao.module.search.controller.admin.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 索引模型 Response VO")
@Data
@ExcelIgnoreUnannotated
public class SearchIndexModelRespVO {

    @Schema(description = "模型主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "13241")
    @ExcelProperty("模型主键ID")
    private Long id;

    @Schema(description = "模型名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @ExcelProperty("模型名称")
    private String name;

    @Schema(description = "模型唯一标识编码，索引名", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("模型唯一标识编码，索引名")
    private String code;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "备注", example = "你猜")
    @ExcelProperty("备注")
    private String remark;

}