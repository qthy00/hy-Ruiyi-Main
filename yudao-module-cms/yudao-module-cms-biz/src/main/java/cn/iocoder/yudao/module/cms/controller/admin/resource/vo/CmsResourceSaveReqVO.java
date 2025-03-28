package cn.iocoder.yudao.module.cms.controller.admin.resource.vo;

import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import org.springframework.web.multipart.MultipartFile;

@Schema(description = "管理后台 - CMS资源新增/修改 Request VO")
@Data
@Builder
public class CmsResourceSaveReqVO {

    @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED, example = "7063")
    private Long id;

    @Schema(description = "站点id", requiredMode = Schema.RequiredMode.REQUIRED, example = "15758")
    private Long siteId;

    @Schema(description = "站点信息", requiredMode = Schema.RequiredMode.REQUIRED)
    private CmsSiteDO site;

    @Schema(description = "资源名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋艿")
    private String name;

    @Schema(description = "资源文件", requiredMode = Schema.RequiredMode.REQUIRED)
    private MultipartFile file;

    @Schema(description = "备注", example = "你说的对")
    private String remark;

}