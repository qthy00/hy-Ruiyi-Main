package cn.iocoder.yudao.module.cms.controller.admin.resource.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - CMS资源 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsResourceRespVO {

    @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED, example = "7063")
    @ExcelProperty("id")
    private Long id;

    @Schema(description = "站点id", requiredMode = Schema.RequiredMode.REQUIRED, example = "15758")
    @ExcelProperty("站点id")
    private Long siteId;

    @Schema(description = "资源类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("资源类型")
    private String resourceType;

    @Schema(description = "存储类型（本地=local，阿里SSO=sso）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("存储类型（本地=local，阿里SSO=sso）")
    private String storageType;

    @Schema(description = "资源名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋艿")
    @ExcelProperty("资源名称")
    private String name;

    @Schema(description = "文件保存路径", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("文件保存路径")
    private String path;

    @Schema(description = "后缀名，不带.", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("后缀名，不带.")
    private String suffix;

    @Schema(description = "宽")
    @ExcelProperty("宽")
    private Integer width;

    @Schema(description = "高")
    @ExcelProperty("高")
    private Integer height;

    @Schema(description = "文件大小", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("文件大小")
    private Long fileSize;

    @Schema(description = "来源地址", example = "https://www.qthy.cc")
    @ExcelProperty("来源地址")
    private String sourceUrl;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("状态")
    private Integer status;

    @Schema(description = "引用关系")
    @ExcelProperty("引用关系")
    private String usageInfo;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "备注", example = "你说的对")
    @ExcelProperty("备注")
    private String remark;

}