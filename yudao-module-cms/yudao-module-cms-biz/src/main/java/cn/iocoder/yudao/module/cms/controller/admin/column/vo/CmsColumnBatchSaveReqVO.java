package cn.iocoder.yudao.module.cms.controller.admin.column.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/3 16:00
 **/
@Schema(description = "管理后台 - 栏目批量新增 Request VO")
@Data
public class CmsColumnBatchSaveReqVO {

    @Schema(description = "所属站点ID")
    private Long siteId;

    @Schema(description = "栏目父ID")
    private Long parentId;

    @Schema(description = "栏目树")
    @NotNull
    private String catalogs;
}
