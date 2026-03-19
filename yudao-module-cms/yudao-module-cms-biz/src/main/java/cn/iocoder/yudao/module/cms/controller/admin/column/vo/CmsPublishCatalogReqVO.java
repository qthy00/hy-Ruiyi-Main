package cn.iocoder.yudao.module.cms.controller.admin.column.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/3 21:47
 **/
@Schema(description = "CMS- 发布栏目 Request VO")
@Data
public class CmsPublishCatalogReqVO {

    @Schema(description = "发布栏目ID")
    @NotNull
    private List<Long> ids;

    @Schema(description = "是否发布子栏目")
    private Boolean publishChild;

    @Schema(description = "是否发布栏目内容")
    private Boolean publishDetail;

    @Schema(description = "发布内容状态")
    private String publishStatus;
}
