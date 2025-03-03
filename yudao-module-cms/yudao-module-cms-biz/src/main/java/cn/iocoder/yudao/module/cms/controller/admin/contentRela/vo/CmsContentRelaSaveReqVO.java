package cn.iocoder.yudao.module.cms.controller.admin.contentRela.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 相关内容新增/修改 Request VO")
@Data
public class CmsContentRelaSaveReqVO {

    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "20515")
    private Long id;

    @Schema(description = "内容ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "18980")
    @NotNull(message = "内容ID不能为空")
    private Long contentId;

    @Schema(description = "关联内容ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "20159")
    @NotNull(message = "关联内容ID不能为空")
    private Long relaContentId;

    @Schema(description = "备注", example = "你说的对")
    private String remark;

    @Schema(description = "所属站点ID", example = "14228")
    private Long siteId;

}