package cn.iocoder.yudao.module.cms.controller.admin.paper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Schema(description = "管理后台 - 试卷题目关联新增/修改 Request VO")
@Data
public class CmsExamPaperQuestionSaveReqVO {

    @Schema(description = "索引", requiredMode = Schema.RequiredMode.REQUIRED, example = "28967")
    private Long id;

    @Schema(description = "试卷表id", requiredMode = Schema.RequiredMode.REQUIRED, example = "7378")
    @NotNull(message = "试卷表id不能为空")
    private Long paperId;

    @Schema(description = "题目id", requiredMode = Schema.RequiredMode.REQUIRED, example = "14715")
    @NotNull(message = "题目id不能为空")
    private Long questionId;

    @Schema(description = "题型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "题型不能为空")
    private Integer questionType;

    @Schema(description = "本题分值", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "本题分值不能为空")
    private BigDecimal score;

    @Schema(description = "题目排序", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "题目排序不能为空")
    private Short sort;

}