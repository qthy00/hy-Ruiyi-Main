package cn.iocoder.yudao.module.cms.controller.admin.content.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 文章详情新增/修改 Request VO")
@Data
public class CmsArticleSaveReqVO {

    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "12681")
    private Long contentId;

    @Schema(description = "站点ID", example = "13728")
    private Long siteId;

    @Schema(description = "文章正文（json格式）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "文章正文（json格式）不能为空")
    private String contentHtml;

    @Schema(description = "分页标题")
    private String pageTitles;

    @Schema(description = "是否下载远程图片", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "是否下载远程图片不能为空")
    private Boolean downloadRemoteImage;

    @Schema(description = "控件类型")
    private String format;

}