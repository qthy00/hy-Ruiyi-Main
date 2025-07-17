package cn.iocoder.yudao.module.tools.controller.admin.testSession.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 测试记录 Response VO")
@Data
@ExcelIgnoreUnannotated
public class TestSessionRespVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "18144")
    @ExcelProperty("索引ID")
    private Long id;

    @Schema(description = "站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "2950")
    @ExcelProperty("站点ID")
    private Long siteId;

    @Schema(description = "用户ID，可匿名测试", requiredMode = Schema.RequiredMode.REQUIRED, example = "10120")
    @ExcelProperty("用户ID，可匿名测试")
    private Long userId;

    @Schema(description = "E/I/S/N/T/F/J/P 分数", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("E/I/S/N/T/F/J/P 分数")
    private String dimensionScores;

    @Schema(description = " 题号 → A/B", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty(" 题号 → A/B")
    private String answers;

    @Schema(description = "结果简介", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("结果简介")
    private String resultSummary;

    @Schema(description = "历史版本", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("历史版本")
    private String recommendation;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}