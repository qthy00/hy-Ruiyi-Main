package cn.iocoder.yudao.module.statistic.controller.admin.record.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 用户答题记录 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsAnswerRecordsRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "10730")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "用户唯一id", requiredMode = Schema.RequiredMode.REQUIRED, example = "21169")
    @ExcelProperty("用户唯一id")
    private String uid;

    @Schema(description = "所属题目ID", example = "9195")
    @ExcelProperty("所属题目ID")
    private Long questionId;

    @Schema(description = "用户的答案")
    @ExcelProperty("用户的答案")
    private String userAnswer;

    @Schema(description = "是否正确", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否正确")
    private Boolean correct;

    @Schema(description = "得分")
    @ExcelProperty("得分")
    private Double score;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}