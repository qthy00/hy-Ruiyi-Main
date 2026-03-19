package cn.iocoder.yudao.module.cms.controller.admin.paper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import cn.idev.excel.annotation.*;

@Schema(description = "管理后台 - 试卷题目关联 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsExamPaperQuestionRespVO {

    @Schema(description = "索引", requiredMode = Schema.RequiredMode.REQUIRED, example = "28967")
    @ExcelProperty("索引")
    private Long id;

    @Schema(description = "试卷表id", requiredMode = Schema.RequiredMode.REQUIRED, example = "7378")
    @ExcelProperty("试卷表id")
    private Long paperId;

    @Schema(description = "题目id", requiredMode = Schema.RequiredMode.REQUIRED, example = "14715")
    @ExcelProperty("题目id")
    private Long questionId;

    @Schema(description = "题型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("题型")
    private Integer questionType;

    @Schema(description = "本题分值", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("本题分值")
    private BigDecimal score;

    @Schema(description = "题目排序", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("题目排序")
    private Short sort;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}