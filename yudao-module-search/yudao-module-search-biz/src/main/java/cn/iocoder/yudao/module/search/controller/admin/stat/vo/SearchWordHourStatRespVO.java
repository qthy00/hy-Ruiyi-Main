package cn.iocoder.yudao.module.search.controller.admin.stat.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 搜索词小时统计数据 Response VO")
@Data
@ExcelIgnoreUnannotated
public class SearchWordHourStatRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "24586")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "统计周期，格式：yyyyMMddHH", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("统计周期，格式：yyyyMMddHH")
    private String hour;

    @Schema(description = "搜索词ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "30286")
    @ExcelProperty("搜索词ID")
    private Long wordId;

    @Schema(description = "搜索词（冗余）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("搜索词（冗余）")
    private String word;

    @Schema(description = "检索次数", requiredMode = Schema.RequiredMode.REQUIRED, example = "20835")
    @ExcelProperty("检索次数")
    private Long searchCount;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}