package cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 页面部件 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsPageWidgetRespVO {

    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "23878")
    @ExcelProperty("ID")
    private Long id;

    @Schema(description = "所属栏目ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "21196")
    @ExcelProperty("所属栏目ID")
    private Long catalogId;

    @Schema(description = "栏目名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "21196")
    @ExcelProperty("栏目名称")
    private String catalogName;


    @Schema(description = "类型ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("类型ID")
    private String type;

    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @ExcelProperty("名称")
    private String name;

    @Schema(description = "编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("编码")
    private String code;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("状态")
    private Integer status;

    @Schema(description = "发布通道编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("发布通道编码")
    private String publishPipeCode;

    @Schema(description = "模板")
    @ExcelProperty("模板")
    private String template;

    @Schema(description = "发布目录", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("发布目录")
    private String path;

    @Schema(description = "编辑页面路由地址", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("编辑页面路由地址")
    private String route;


}