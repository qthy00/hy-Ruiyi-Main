package cn.iocoder.yudao.module.member.controller.admin.qBank.paper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 存储用户的交卷情况新增/修改 Request VO")
@Data
public class MemberPaperSaveReqVO {

    @Schema(description = "用户试卷ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "24537")
    private Long id;

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "32093")
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @Schema(description = "试卷ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "15591")
    @NotNull(message = "试卷ID不能为空")
    private Long paperId;

    @Schema(description = "开考时间")
    private LocalDateTime startTime;

    @Schema(description = "交卷时间")
    private LocalDateTime submitTime;

    @Schema(description = "得分")
    private Integer score;

    @Schema(description = "状态（0=未交卷，1=已交卷，2=批改中，3=已批改）", example = "1")
    private Integer status;

}