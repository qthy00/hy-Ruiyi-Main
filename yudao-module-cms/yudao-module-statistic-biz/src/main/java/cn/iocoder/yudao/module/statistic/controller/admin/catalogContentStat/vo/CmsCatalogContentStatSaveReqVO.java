package cn.iocoder.yudao.module.statistic.controller.admin.catalogContentStat.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 栏目内容统计数据新增/修改 Request VO")
@Data
public class CmsCatalogContentStatSaveReqVO {

    @Schema(description = "栏目ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "32064")
    private Long catalogId;

    @Schema(description = "站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "14343")
    @NotNull(message = "站点ID不能为空")
    private Long siteId;

    @Schema(description = "初稿内容数", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "初稿内容数不能为空")
    private Integer draftTotal;

    @Schema(description = "待发布内容数", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "待发布内容数不能为空")
    private Integer toPublishTotal;

    @Schema(description = "已发布内容数", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "已发布内容数不能为空")
    private Integer publishedTotal;

    @Schema(description = "已下线内容数", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "已下线内容数不能为空")
    private Integer offlineTotal;

    @Schema(description = "重新编辑内容数", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "重新编辑内容数不能为空")
    private Integer editingTotal;

}