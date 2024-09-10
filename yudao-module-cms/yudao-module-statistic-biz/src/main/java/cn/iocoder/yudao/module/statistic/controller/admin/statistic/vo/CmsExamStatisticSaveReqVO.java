package cn.iocoder.yudao.module.statistic.controller.admin.statistic.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 用户答题统计新增/修改 Request VO")
@Data
public class CmsExamStatisticSaveReqVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "29680")
    private Long id;

    @Schema(description = "用户唯一id", requiredMode = Schema.RequiredMode.REQUIRED, example = "20437")
    @NotEmpty(message = "用户唯一id不能为空")
    private String uid;

    @Schema(description = "总做题数量")
    private Integer totalQuestions;

    @Schema(description = "答对的题目数量")
    private Integer correctQuestions;

    @Schema(description = "正确率")
    private Double accuracy;

    @Schema(description = "平均得分")
    private Double averageScore;

}