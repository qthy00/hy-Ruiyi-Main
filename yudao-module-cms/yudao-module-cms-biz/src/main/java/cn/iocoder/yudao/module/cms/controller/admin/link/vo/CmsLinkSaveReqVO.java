package cn.iocoder.yudao.module.cms.controller.admin.link.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 网站友链配置新增/修改 Request VO")
@Data
public class CmsLinkSaveReqVO {

    @Schema(description = "索引", requiredMode = Schema.RequiredMode.REQUIRED, example = "3738")
    private Long id;

    @Schema(description = "归属网站id", requiredMode = Schema.RequiredMode.REQUIRED, example = "23303")
    private Long siteId;

    @Schema(description = "分组ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "8996")
    @NotNull(message = "分组ID不能为空")
    private Long groupId;

    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @NotEmpty(message = "名称不能为空")
    private String name;

    @Schema(description = "图标")
    private String logo;

    @Schema(description = "链接", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://www.qthy.cc")
    @NotEmpty(message = "链接不能为空")
    private String url;

    @Schema(description = "介绍")
    private String introduce;

    @Schema(description = "到期时间")
    private LocalDateTime expirationTime;


}