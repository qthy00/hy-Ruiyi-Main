package cn.iocoder.yudao.module.cms.controller.admin.site.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.*;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/2 17:47
 **/
@Schema(description = "管理后台 - 发布站点 Request VO")
@Data
public class CmsPublishSiteReqVO {

    @Schema(description = "站点ID")
    @NotNull(message = "站点ID不能为空")
    private Long id;

    @Schema(description = "是否只发布首页")
    @NotNull(message = "是否只发布首页不能为空")
    private Boolean publishIndex;

    @Schema(description = "发布内容状态")
    private String contentStatus;
}
