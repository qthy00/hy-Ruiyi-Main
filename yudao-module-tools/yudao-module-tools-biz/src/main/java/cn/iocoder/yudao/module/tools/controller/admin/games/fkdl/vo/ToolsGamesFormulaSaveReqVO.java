package cn.iocoder.yudao.module.tools.controller.admin.games.fkdl.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 方块大陆-合成公式新增/修改 Request VO")
@Data
public class ToolsGamesFormulaSaveReqVO {


    @Schema(description = "游戏名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String game;

    @Schema(description = "道具1", requiredMode = Schema.RequiredMode.REQUIRED, example = "26383")
    @NotNull(message = "道具1不能为空")
    private Integer propaId;

    @Schema(description = "道具2", requiredMode = Schema.RequiredMode.REQUIRED, example = "15453")
    @NotNull(message = "道具2不能为空")
    private Integer propbId;

    @Schema(description = "合成结果", requiredMode = Schema.RequiredMode.REQUIRED, example = "6330")
    @NotNull(message = "合成结果不能为空")
    private Integer resultId;

    @Schema(description = "合成概率，1至100", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "合成概率，1至100不能为空")
    private Integer percentage;

    @Schema(description = "配方提交者", requiredMode = Schema.RequiredMode.REQUIRED)
    private String author;

}