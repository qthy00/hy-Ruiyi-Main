package cn.iocoder.yudao.module.cms.controller.app.tag.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author Lilia
 * @Description CMS标签响应VO
 * @date 2024-06-16 15:30
 **/
@Data
@Schema(description = "用户 APP - CMS标签 Response VO")
public class AppCmsTagRespVO {
    @Schema(description = "分类编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    private Long id;

    @Schema(description = "分类名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "办公文具")
    @NotBlank(message = "分类名称不能为空")
    private String name;

    @Schema(description = "是否默认")
    private Integer isDefault;

    @Schema(description = "别名")
    private String aliasName;
}
