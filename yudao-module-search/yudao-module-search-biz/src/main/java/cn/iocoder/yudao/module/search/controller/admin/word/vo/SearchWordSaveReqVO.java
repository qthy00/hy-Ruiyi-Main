package cn.iocoder.yudao.module.search.controller.admin.word.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 搜索词统计新增/修改 Request VO")
@Data
public class SearchWordSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "3268")
    private Long id;

    @Schema(description = "搜索词", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "搜索词不能为空")
    private String word;

    @Schema(description = "历史总搜索次数", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "历史总搜索次数不能为空")
    private Long searchTotal;

    @Schema(description = "置顶标识")
    private Long topFlag;

    @Schema(description = "置顶结束时间")
    private LocalDateTime topDate;

    @Schema(description = "来源标识，例如：cms:siteId")
    private String source;

    @Schema(description = "备注", example = "你猜")
    private String remark;

}