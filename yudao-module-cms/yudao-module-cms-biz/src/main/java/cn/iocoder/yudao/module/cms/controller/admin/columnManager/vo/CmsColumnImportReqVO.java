package cn.iocoder.yudao.module.cms.controller.admin.columnManager.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author Lilia
 * @Description
 * @date 2024/4/24 11:40
 **/
@Schema(description = "CMS - 栏目导入 Request VO")
@Data
@Builder
public class CmsColumnImportReqVO {
    @Schema(description = "Excel 文件", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Excel 文件不能为空")
    private MultipartFile file;

    @Schema(description = "是否支持更新", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
    @NotNull(message = "是否支持更新不能为空")
    private Boolean updateSupport;

    @Schema(description = "所属站点", example = "1")
    private Long siteId;
}
