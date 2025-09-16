package cn.iocoder.yudao.module.member.controller.admin.paper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import cn.idev.excel.annotation.*;

@Schema(description = "管理后台 - 用户试卷答题 Response VO")
@Data
@ExcelIgnoreUnannotated
public class MemberPaperAnswerRespVO {

    @Schema(description = "用户试卷ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1406")
    @ExcelProperty("用户试卷ID")
    private Long id;

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "19482")
    @ExcelProperty("用户ID")
    private Long userId;

    @Schema(description = "用户试卷ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "23284")
    @ExcelProperty("用户试卷ID")
    private Long paperId;

    @Schema(description = "题目ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "12650")
    @ExcelProperty("题目ID")
    private Long questionId;

    @Schema(description = "用户答案")
    @ExcelProperty("用户答案")
    private String userAnswer;

    @Schema(description = "是否正确（0=错，1=对，NULL=待批改）")
    @ExcelProperty("是否正确（0=错，1=对，NULL=待批改）")
    private Integer isCorrect;

    @Schema(description = "得分")
    @ExcelProperty("得分")
    private Integer score;

    @Schema(description = "答题用时（秒）")
    @ExcelProperty("答题用时（秒）")
    private Integer spendTime;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}