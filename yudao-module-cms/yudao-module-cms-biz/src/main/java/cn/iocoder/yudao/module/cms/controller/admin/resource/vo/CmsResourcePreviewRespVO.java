package cn.iocoder.yudao.module.cms.controller.admin.resource.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - CMS资源预览 Response VO")
@Data
public class CmsResourcePreviewRespVO {

    @Schema(description = "总页数",  example = "7063")
    private Integer totalPages;

    @Schema(description = "预览页面")
    private List<String> images;

}