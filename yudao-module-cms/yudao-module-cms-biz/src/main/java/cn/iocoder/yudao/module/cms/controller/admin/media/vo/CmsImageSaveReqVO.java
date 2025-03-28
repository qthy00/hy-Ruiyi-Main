package cn.iocoder.yudao.module.cms.controller.admin.media.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 图片新增/修改 Request VO")
@Data
public class CmsImageSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "22313")
    private Long id;

    @Schema(description = "所属站点ID", example = "24642")
    private Long siteId;

    @Schema(description = "所属内容ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "12360")
    @NotNull(message = "所属内容ID不能为空")
    private Long contentId;

    @Schema(description = "图片标题", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "图片标题不能为空")
    private String title;

    @Schema(description = "图片摘要", example = "你说的对")
    private String description;

    @Schema(description = "图片原文件名", requiredMode = Schema.RequiredMode.REQUIRED, example = "李四")
    @NotEmpty(message = "图片原文件名不能为空")
    private String fileName;

    @Schema(description = "图片路径", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "图片路径不能为空")
    private String path;

    @Schema(description = "图片类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotEmpty(message = "图片类型不能为空")
    private String imageType;

    @Schema(description = "图片文件大小", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "图片文件大小不能为空")
    private Long fileSize;

    @Schema(description = "图片宽度", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "图片宽度不能为空")
    private Integer width;

    @Schema(description = "图片高度", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "图片高度不能为空")
    private Integer height;

    @Schema(description = "跳转链接", example = "https://www.qthy.cc")
    private String redirectUrl;

    @Schema(description = "点击量", example = "12734")
    private String hitCount;

    @Schema(description = "排序字段", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "排序字段不能为空")
    private Long sortFlag;

    @Schema(description = "备注", example = "你猜")
    private String remark;

}