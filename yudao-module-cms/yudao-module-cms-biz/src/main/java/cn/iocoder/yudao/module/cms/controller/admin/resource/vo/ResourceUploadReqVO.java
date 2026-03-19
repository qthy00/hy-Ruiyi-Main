package cn.iocoder.yudao.module.cms.controller.admin.resource.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Schema(description = "管理后台 - 上传文件 Request VO")
@Data
public class ResourceUploadReqVO {

    @Schema(description = "资源ID", example = "1234")
    private Long id;

    @Schema(description = "站点ID", example = "1234")
    private Long siteId;

    @Schema(description = "文件名", example = "file")
    private String name;

    @Schema(description = "文件附件", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "文件附件不能为空")
    private MultipartFile file;

    @Schema(description = "文件附件", example = "haoyou.png")
    private String path;

    @Schema(description = "文件类目", example = "news")
    private String category;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "是否同步处理资源")
    private Boolean isAsync;

}
