package cn.iocoder.yudao.module.tools.controller.admin.games.formula.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 方块大陆-合成公式 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ToolsGamesFormulaRespVO {

    @Schema(description = "索引", requiredMode = Schema.RequiredMode.REQUIRED, example = "14559")
    @ExcelProperty("索引")
    private Integer id;

    @Schema(description = "道具1", requiredMode = Schema.RequiredMode.REQUIRED, example = "26383")
    @ExcelProperty("道具1")
    private Integer propaId;
    private String propaName;
    private String propaUrl;
    private Integer propaColor;

    @Schema(description = "道具2", requiredMode = Schema.RequiredMode.REQUIRED, example = "15453")
    @ExcelProperty("道具2")
    private Integer propbId;
    private String propbName;
    private String propbUrl;
    private Integer propbColor;
    @Schema(description = "合成结果", requiredMode = Schema.RequiredMode.REQUIRED, example = "6330")
    @ExcelProperty("合成结果")
    private Integer resultId;
    private String resultName;
    private String resultUrl;
    private Integer resultColor;
    @Schema(description = "合成概率，1至100", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("合成概率，1至100")
    private Integer percentage;

    @Schema(description = "配方提交者", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("配方提交者")
    private String author;

    @Schema(description = "是否已审核，默认0未审核，用户提交未审核，则只有用户自己可以查询到。", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否已审核，默认0未审核，用户提交未审核，则只有用户自己可以查询到。")
    private Integer isExamine;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}