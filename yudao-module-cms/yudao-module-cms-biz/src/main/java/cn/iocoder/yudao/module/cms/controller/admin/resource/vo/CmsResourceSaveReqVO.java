package cn.iocoder.yudao.module.cms.controller.admin.resource.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - CMS资源新增/修改 Request VO")
@Data
public class CmsResourceSaveReqVO {

    @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED, example = "7063")
    private Long id;

    @Schema(description = "站点id", requiredMode = Schema.RequiredMode.REQUIRED, example = "15758")
    @NotNull(message = "站点id不能为空")
    private Long siteId;

    @Schema(description = "资源类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotEmpty(message = "资源类型不能为空")
    private String resourceType;

    @Schema(description = "存储类型（本地=local，阿里SSO=sso）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotEmpty(message = "存储类型（本地=local，阿里SSO=sso）不能为空")
    private String storageType;

    @Schema(description = "资源名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋艿")
    @NotEmpty(message = "资源名称不能为空")
    private String name;

    @Schema(description = "文件保存路径", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "文件保存路径不能为空")
    private String path;

    @Schema(description = "后缀名，不带.", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "后缀名，不带.不能为空")
    private String suffix;

    @Schema(description = "宽")
    private Integer width;

    @Schema(description = "高")
    private Integer height;

    @Schema(description = "文件大小", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "文件大小不能为空")
    private Long fileSize;

    @Schema(description = "来源地址", example = "https://www.qthy.cc")
    private String sourceUrl;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "引用关系")
    private String usageInfo;

    @Schema(description = "备注", example = "你说的对")
    private String remark;

}