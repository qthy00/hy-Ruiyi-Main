package cn.iocoder.yudao.module.cms.controller.admin.site.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/25 19:20
 **/
@Schema(description = "管理后台 - 站点扩展配置 Request VO")
@Data
public class CmsSiteExtendSaveReqVO {

    @Schema(description = "站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "16555")
    private Long id;

    @Schema(description = "站点扩展配置", requiredMode = Schema.RequiredMode.REQUIRED)
    private Map<String, String> configs;
}
