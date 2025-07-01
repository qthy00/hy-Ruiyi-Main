package cn.iocoder.yudao.module.tools.controller.admin.games.formula.vo;

import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 方块大陆-合成公式分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ToolsGamesFormulaPageReqVO extends PageParam {

    @Schema(description = "道具1", example = "26383")
    private Integer propaId;

    @Schema(description = "道具2", example = "15453")
    private Integer propbId;

    @Schema(description = "合成结果", example = "6330")
    private Integer resultId;

    @Schema(description = "合成概率，1至100")
    private Integer percentage;

    @Schema(description = "配方提交者")
    private String author;

    @Schema(description = "是否已审核，默认0未审核，用户提交未审核，则只有用户自己可以查询到。")
    private Integer isExamine;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}