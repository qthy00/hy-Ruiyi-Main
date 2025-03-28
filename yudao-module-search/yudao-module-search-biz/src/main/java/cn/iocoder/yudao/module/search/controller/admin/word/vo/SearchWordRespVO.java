package cn.iocoder.yudao.module.search.controller.admin.word.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 搜索词统计 Response VO")
@Data
@ExcelIgnoreUnannotated
public class SearchWordRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "3268")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "搜索词", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("搜索词")
    private String word;

    @Schema(description = "历史总搜索次数", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("历史总搜索次数")
    private Long searchTotal;

    @Schema(description = "置顶标识")
    @ExcelProperty("置顶标识")
    private Long topFlag;

    @Schema(description = "置顶结束时间")
    @ExcelProperty("置顶结束时间")
    private LocalDateTime topDate;

    @Schema(description = "来源标识，例如：cms:siteId")
    @ExcelProperty("来源标识，例如：cms:siteId")
    private String source;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "备注", example = "你猜")
    @ExcelProperty("备注")
    private String remark;

}