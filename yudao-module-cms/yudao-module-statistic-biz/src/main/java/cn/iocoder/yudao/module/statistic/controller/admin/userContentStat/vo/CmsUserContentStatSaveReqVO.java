package cn.iocoder.yudao.module.statistic.controller.admin.userContentStat.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 后台用户内容统计数据新增/修改 Request VO")
@Data
public class CmsUserContentStatSaveReqVO {

    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "6525")
    private Long id;

    @Schema(description = "站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "7391")
    @NotNull(message = "站点ID不能为空")
    private Long siteId;

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "28347")
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @Schema(description = "用户名", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @NotEmpty(message = "用户名不能为空")
    private String userName;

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