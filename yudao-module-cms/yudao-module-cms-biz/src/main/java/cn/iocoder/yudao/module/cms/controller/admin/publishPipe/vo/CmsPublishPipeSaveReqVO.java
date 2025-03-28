package cn.iocoder.yudao.module.cms.controller.admin.publishPipe.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 发布通道新增/修改 Request VO")
@Data
public class CmsPublishPipeSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "12963")
    private Long id;

    @Schema(description = "站点ID", example = "3349")
    private Long siteId;

    @Schema(description = "发布点名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @NotEmpty(message = "发布点名称不能为空")
    private String name;

    @Schema(description = "发布点编码（同站点唯一标识）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "发布点编码（同站点唯一标识）不能为空")
    private String code;

    @Schema(description = "状态 ", example = "2")
    @NotNull(message = "状态 0不能为空")
    private Integer status;

    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "排序不能为空")
    private Long sort;

    @Schema(description = "备注", example = "你说的对")
    private String remark;

}