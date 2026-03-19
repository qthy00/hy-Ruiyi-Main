package cn.iocoder.yudao.module.cms.controller.admin.words.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 标签词 Response VO")
@Data
public class CmsTagsRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "4967")
    private Long id;

    @Schema(description = "分组ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "6541")
    private Long groupId;

    @Schema(description = "词汇", requiredMode = Schema.RequiredMode.REQUIRED)
    private String word;


}