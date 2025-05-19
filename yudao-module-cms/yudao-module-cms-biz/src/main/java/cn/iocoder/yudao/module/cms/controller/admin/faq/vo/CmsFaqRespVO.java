package cn.iocoder.yudao.module.cms.controller.admin.faq.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 常见问题 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsFaqRespVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "3658")
    @ExcelProperty("索引ID")
    private Long id;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("状态")
    private Integer status;

    @Schema(description = "问题标题")
    @ExcelProperty("问题标题")
    private String question;

    @Schema(description = "问题解答内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("问题解答内容")
    private String answer;

    @Schema(description = "问题分类", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("问题分类")
    private Integer category;

    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("排序")
    private Integer sort;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}