package cn.iocoder.yudao.module.search.controller.admin.dict.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 自定义词词库 Response VO")
@Data
@ExcelIgnoreUnannotated
public class SearchDictWordRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "30877")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "类型（WORD,STOP）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("类型（WORD,STOP）")
    private String wordType;

    @Schema(description = "自定义词", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("自定义词")
    private String word;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "备注", example = "你说的对")
    @ExcelProperty("备注")
    private String remark;

}