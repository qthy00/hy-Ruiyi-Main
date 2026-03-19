package cn.iocoder.yudao.module.cms.controller.admin.siteProperty.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 站点自定义属性新增/修改 Request VO")
@Data
public class CmsSitePropertySaveReqVO {

    @Schema(description = "属性ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "6868")
    private Long id;

    @Schema(description = "站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "32146")
    private Long siteId;

    @Schema(description = "属性名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "赵六")
    @NotEmpty(message = "属性名称不能为空")
    private String propName;

    @Schema(description = "属性编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "属性编码不能为空")
    private String propCode;

    @Schema(description = "属性值")
    private String propValue;

    @Schema(description = "属性值")
    private Long categoryId;

    @Schema(description = "备注", example = "随便")
    private String remark;

}