package cn.iocoder.yudao.module.cms.controller.admin.link.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 友链分组新增/修改 Request VO")
@Data
public class CmsLinkGroupSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "6599")
    private Long id;

    @Schema(description = "所属站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "607")
    private Long siteId;

    @Schema(description = "分组名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "赵六")
    @NotEmpty(message = "分组名称不能为空")
    private String name;

    @Schema(description = "分组编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "分组编码不能为空")
    private String code;

    @Schema(description = "备注", example = "你说的对")
    private String remark;

}