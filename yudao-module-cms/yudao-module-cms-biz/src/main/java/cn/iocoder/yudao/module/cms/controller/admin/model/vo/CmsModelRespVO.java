package cn.iocoder.yudao.module.cms.controller.admin.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 内容模型 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsModelRespVO {

    @Schema(description = "模型ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "7453")
    @ExcelProperty("模型ID")
    private Long id;

    @Schema(description = "模型分类", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("模型分类")
    private String ownerType;

    @Schema(description = "模型分类关联ID", example = "3263")
    @ExcelProperty("模型分类关联ID")
    private String ownerId;

    @Schema(description = "模型名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "赵六")
    @ExcelProperty("模型名称")
    private String name;

    @Schema(description = "唯一标识编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("唯一标识编码")
    private String code;

    @Schema(description = "模型数据保存表名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @ExcelProperty("模型数据保存表名")
    private String tableName;

    @Schema(description = "内容类型", example = "image")
    @ExcelProperty("内容类型")
    private String contentType;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "备注", example = "你说的对")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "是否为默认表")
    @ExcelProperty("是否为默认表")
    private Boolean isDefaultTable;
}