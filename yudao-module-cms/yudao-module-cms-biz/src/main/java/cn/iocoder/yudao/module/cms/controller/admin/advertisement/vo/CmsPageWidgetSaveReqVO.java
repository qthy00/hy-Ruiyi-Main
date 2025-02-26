package cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 页面部件新增/修改 Request VO")
@Data
public class CmsPageWidgetSaveReqVO {

    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "23878")
    private Long id;

    @Schema(description = "所属站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "19188")
    private Long siteId;

    @Schema(description = "所属栏目ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "21196")
    @Min(0)
    private Long catalogId;


    @Schema(description = "页面部件类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotEmpty(message = "页面部件类型不能为空")
    private String type;

    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @NotEmpty(message = "名称不能为空")
    private String name;

    @Schema(description = "编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "编码不能为空")
    private String code;


    @Schema(description = "发布通道", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "发布通道不能为空")
    private String publishPipeCode;

    @Schema(description = "模板")
    private String template;

    @Schema(description = "静态化目录", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "静态化目录不能为空")
    private String path;

    
    @Schema(description = "页面部件内容")
    private String contentStr;

    @Schema(description = "备注", example = "你猜")
    private String remark;

}