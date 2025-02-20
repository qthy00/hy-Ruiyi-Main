package cn.iocoder.yudao.module.cms.controller.admin.template.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 模板管理新增/修改 Request VO")
@Data
public class CmsTemplateSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "89")
    private Long id;

    @Schema(description = "站点ID")
    private Long siteId;

    @Schema(description = "发布通道", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "发布通道不能为空")
    private String publishPipeCode;

    @Schema(description = "模板名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "模板名称不能为空")
    private String path;

    @Schema(description = "模板内容")
    private String content;

    @Schema(description = "备注", example = "你猜")
    private String remark;

}