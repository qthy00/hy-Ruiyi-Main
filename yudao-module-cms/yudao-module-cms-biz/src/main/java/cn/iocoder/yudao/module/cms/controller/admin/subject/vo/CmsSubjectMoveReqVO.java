package cn.iocoder.yudao.module.cms.controller.admin.subject.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2024-05-31 17:04
 **/
@Schema(description = "管理后台 - 科目移动 Request VO")
@Data
public class CmsSubjectMoveReqVO {

    @Schema(description = "编号")
    @NotNull(message = "编号不能为空")
    private Long id;

    @Schema(description = "目标栏目ID")
    @NotNull(message = "栏目ID不能为空")
    private Long categoryId;

    @Schema(description = "源栏目ID")
    @NotNull(message = "源栏目ID不能为空")
    public Long fromCategoryId;
}