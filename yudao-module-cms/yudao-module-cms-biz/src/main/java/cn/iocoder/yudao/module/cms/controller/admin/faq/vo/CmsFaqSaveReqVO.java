package cn.iocoder.yudao.module.cms.controller.admin.faq.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 常见问题新增/修改 Request VO")
@Data
public class CmsFaqSaveReqVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "3658")
    private Long id;

    @Schema(description = "站点ID")
    private Long siteId;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "问题标题")
    private String question;

    @Schema(description = "问题解答内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "问题解答内容不能为空")
    private String answer;

    @Schema(description = "问题分类", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "问题分类不能为空")
    private Integer category;

    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "排序不能为空")
    private Integer sort;

}