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

    @Schema(description = "站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "30127")
    @NotNull(message = "站点ID不能为空")
    private Long siteId;

    @Schema(description = "发布通道编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "发布通道编码不能为空")
    private String publishPipeCode;

    @Schema(description = "模板路径", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "模板路径不能为空")
    private String path;

    @Schema(description = "模板内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "模板内容不能为空")
    private byte[] content;

    @Schema(description = "模板文件大小", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "模板文件大小不能为空")
    private Integer filesize;

    @Schema(description = "备注", example = "你猜")
    private String remark;

}