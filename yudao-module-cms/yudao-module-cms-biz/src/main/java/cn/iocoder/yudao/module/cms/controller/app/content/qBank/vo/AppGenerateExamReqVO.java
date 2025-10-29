package cn.iocoder.yudao.module.cms.controller.app.content.qBank.vo;

import cn.iocoder.yudao.module.cms.dal.dto.PaperTypeDistributionDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024-09-16 1:21
 **/
@Schema(description = "APP - 用户错题集目录请求 Request VO")
@Data
public class AppGenerateExamReqVO {

    @Schema(description = "工具ID")
    @NotNull
    private Long toolId;

    @Schema(description = "试卷id")
    private Long paperId;

    @Schema(description = "用户id")
    private Long userId;

    @Schema(description = "试卷标题")
    private String title;

    @Schema(description = "科目id")
    @NotNull
    private Long subjectId;

    @Schema(description = "考试时长（分钟）")
    private Integer durationMinutes;

    @Schema(description = "总分")
    private BigDecimal totalScore;

    @Schema(description = "通过分数")
    private BigDecimal passScore;

    @Schema(description = "题型信息")
    private List<PaperTypeDistributionDTO> questionInfo;

}
