package cn.iocoder.yudao.module.tools.controller.admin.testSession.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 测试记录分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class TestSessionPageReqVO extends PageParam {

    @Schema(description = "站点ID", example = "2950")
    private Long siteId;

    @Schema(description = "用户ID，可匿名测试", example = "10120")
    private Long userId;

    @Schema(description = "E/I/S/N/T/F/J/P 分数")
    private String dimensionScores;

    @Schema(description = " 题号 → A/B")
    private String answers;

    @Schema(description = "结果简介")
    private String resultSummary;

    @Schema(description = "历史版本")
    private String recommendation;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}