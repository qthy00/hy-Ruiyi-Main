package cn.iocoder.yudao.module.statistic.controller.admin.statistic.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 用户答题统计 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsExamStatisticRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "29680")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "用户唯一id", requiredMode = Schema.RequiredMode.REQUIRED, example = "20437")
    @ExcelProperty("用户唯一id")
    private String uid;

    @Schema(description = "总做题数量")
    @ExcelProperty("总做题数量")
    private Integer totalQuestions;

    @Schema(description = "答对的题目数量")
    @ExcelProperty("答对的题目数量")
    private Integer correctQuestions;

    @Schema(description = "正确率")
    @ExcelProperty("正确率")
    private Double accuracy;

    @Schema(description = "平均得分")
    @ExcelProperty("平均得分")
    private Double averageScore;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}