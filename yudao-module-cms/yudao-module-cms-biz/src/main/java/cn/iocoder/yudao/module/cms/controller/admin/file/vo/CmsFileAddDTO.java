package cn.iocoder.yudao.module.cms.controller.admin.file.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/18 18:38
 **/
@Schema(description = "管理后台 - 新增文件 Request VO")
@Data
public class CmsFileAddDTO {


    @Schema(description = "所在目录", requiredMode = Schema.RequiredMode.REQUIRED, example = "www")
    @NotEmpty
    private String dir;

    @Schema(description = "文件/目录名", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty
    private String fileName;

    @Schema(description = "是否为目录", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private Boolean isDirectory;
}
