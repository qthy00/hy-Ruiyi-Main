package cn.iocoder.yudao.module.member.controller.admin.paper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import cn.idev.excel.annotation.*;

@Schema(description = "管理后台 - 存储用户的交卷情况 Response VO")
@Data
@ExcelIgnoreUnannotated
public class MemberPaperRespVO {

    @Schema(description = "用户试卷ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "24537")
    @ExcelProperty("用户试卷ID")
    private Long id;

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "32093")
    @ExcelProperty("用户ID")
    private Long userId;

    @Schema(description = "试卷ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "15591")
    @ExcelProperty("试卷ID")
    private Long paperId;

    @Schema(description = "开考时间")
    @ExcelProperty("开考时间")
    private LocalDateTime startTime;

    @Schema(description = "交卷时间")
    @ExcelProperty("交卷时间")
    private LocalDateTime submitTime;

    @Schema(description = "得分")
    @ExcelProperty("得分")
    private Integer score;

    @Schema(description = "状态（0=未交卷，1=已交卷，2=批改中，3=已批改）", example = "1")
    @ExcelProperty("状态（0=未交卷，1=已交卷，2=批改中，3=已批改）")
    private Integer status;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}