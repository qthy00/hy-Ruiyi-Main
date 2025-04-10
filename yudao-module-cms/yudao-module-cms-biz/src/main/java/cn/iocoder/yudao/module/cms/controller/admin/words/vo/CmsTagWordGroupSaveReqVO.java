package cn.iocoder.yudao.module.cms.controller.admin.words.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 标签词组新增/修改 Request VO")
@Data
public class CmsTagWordGroupSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "3963")
    private Long id;

    @Schema(description = "父级ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1718")
    private Long parentId;

    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @NotEmpty(message = "名称不能为空")
    private String name;

    @Schema(description = "唯一编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "唯一编码不能为空")
    @Pattern(regexp = "^[a-zA-Z0-9]+$", message = "唯一编码只能包含字母和数字")
    private String code;

    @Schema(description = "图片", requiredMode = Schema.RequiredMode.REQUIRED)
    private String logo;

    @Schema(description = "所属站点", requiredMode = Schema.RequiredMode.REQUIRED)
    private String owner;
    

}