package cn.iocoder.yudao.module.cms.controller.admin.content.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 文章详情 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsArticleRespVO {

    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "12681")
    @ExcelProperty("ID")
    private Long contentId;

    @Schema(description = "站点ID", example = "13728")
    @ExcelProperty("站点ID")
    private Long siteId;

    @Schema(description = "文章正文（json格式）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("文章正文（json格式）")
    private String contentHtml;

    @Schema(description = "分页标题")
    @ExcelProperty("分页标题")
    private String pageTitles;

    @Schema(description = "是否下载远程图片", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否下载远程图片")
    private Boolean downloadRemoteImage;

    @Schema(description = "控件类型")
    @ExcelProperty("控件类型")
    private String format;

}