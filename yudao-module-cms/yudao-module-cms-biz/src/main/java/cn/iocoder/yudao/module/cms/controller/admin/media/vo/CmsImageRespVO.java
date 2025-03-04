package cn.iocoder.yudao.module.cms.controller.admin.media.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 图片 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsImageRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "22313")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "所属站点ID", example = "24642")
    @ExcelProperty("所属站点ID")
    private Long siteId;

    @Schema(description = "所属内容ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "12360")
    @ExcelProperty("所属内容ID")
    private Long contentId;

    @Schema(description = "图片标题", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("图片标题")
    private String title;

    @Schema(description = "图片摘要", example = "你说的对")
    @ExcelProperty("图片摘要")
    private String description;

    @Schema(description = "图片原文件名", requiredMode = Schema.RequiredMode.REQUIRED, example = "李四")
    @ExcelProperty("图片原文件名")
    private String fileName;

    @Schema(description = "图片路径", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("图片路径")
    private String path;

    @Schema(description = "图片类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("图片类型")
    private String imageType;

    @Schema(description = "图片文件大小", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("图片文件大小")
    private Long fileSize;

    @Schema(description = "图片宽度", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("图片宽度")
    private Integer width;

    @Schema(description = "图片高度", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("图片高度")
    private Integer height;

    @Schema(description = "跳转链接", example = "https://www.qthy.cc")
    @ExcelProperty("跳转链接")
    private String redirectUrl;

    @Schema(description = "点击量", example = "12734")
    @ExcelProperty("点击量")
    private String hitCount;

    @Schema(description = "排序字段", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("排序字段")
    private Long sortFlag;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "备注", example = "你猜")
    @ExcelProperty("备注")
    private String remark;

}