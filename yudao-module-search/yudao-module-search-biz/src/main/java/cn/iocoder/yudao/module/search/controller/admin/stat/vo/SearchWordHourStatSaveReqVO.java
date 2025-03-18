package cn.iocoder.yudao.module.search.controller.admin.stat.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 搜索词小时统计数据新增/修改 Request VO")
@Data
public class SearchWordHourStatSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "24586")
    private Long id;

    @Schema(description = "统计周期，格式：yyyyMMddHH", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "统计周期，格式：yyyyMMddHH不能为空")
    private String hour;

    @Schema(description = "搜索词ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "30286")
    @NotNull(message = "搜索词ID不能为空")
    private Long wordId;

    @Schema(description = "搜索词（冗余）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "搜索词（冗余）不能为空")
    private String word;

    @Schema(description = "检索次数", requiredMode = Schema.RequiredMode.REQUIRED, example = "20835")
    @NotNull(message = "检索次数不能为空")
    private Long searchCount;

}