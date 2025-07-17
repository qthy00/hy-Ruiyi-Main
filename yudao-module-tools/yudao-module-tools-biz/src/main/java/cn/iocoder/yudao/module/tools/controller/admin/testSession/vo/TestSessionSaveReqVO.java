package cn.iocoder.yudao.module.tools.controller.admin.testSession.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 测试记录新增/修改 Request VO")
@Data
public class TestSessionSaveReqVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "18144")
    private Long id;

    @Schema(description = "站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "2950")
    @NotNull(message = "站点ID不能为空")
    private Long siteId;

    @Schema(description = "用户ID，可匿名测试", requiredMode = Schema.RequiredMode.REQUIRED, example = "10120")
    @NotNull(message = "用户ID，可匿名测试不能为空")
    private Long userId;

    @Schema(description = "E/I/S/N/T/F/J/P 分数", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "E/I/S/N/T/F/J/P 分数不能为空")
    private String dimensionScores;

    @Schema(description = " 题号 → A/B", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = " 题号 → A/B不能为空")
    private String answers;

    @Schema(description = "结果简介", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "结果简介不能为空")
    private String resultSummary;

    @Schema(description = "历史版本", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "历史版本不能为空")
    private String recommendation;

}