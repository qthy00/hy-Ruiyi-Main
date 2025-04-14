package cn.iocoder.yudao.module.cms.controller.admin.template.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;

import org.apache.poi.ss.formula.functions.T;
import org.checkerframework.checker.units.qual.N;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 模板管理 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsTemplateRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "89")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "30127")
    @ExcelProperty("站点ID")
    private Long siteId;

    @Schema(description = "发布通道编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("发布通道编码")
    private String publishPipeCode;

    @Schema(description = "发布通道", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("发布通道")
    private String publishPipeName;

    @Schema(description = "模板路径", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("模板路径")
    private String path;

    @Schema(description = "模板内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("模板内容")
    private String content;

    @Schema(description = "模板文件大小", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("模板文件大小")
    private Long filesize;

    @Schema(description = "模板文件大小", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("模板文件大小")
    private String filesizeName;

    @Schema(description = "更新时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("更新时间")
    private Long modifyTime;

    @Schema(description = "备注", example = "你猜")
    @ExcelProperty("备注")
    private String remark;

}