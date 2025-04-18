package cn.iocoder.yudao.module.cms.controller.admin.model.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 内容模型新增/修改 Request VO")
@Data
public class CmsModelSaveReqVO {

    @Schema(description = "模型ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(description = "模型分类", requiredMode = Schema.RequiredMode.REQUIRED)
    private String ownerType;

    @Schema(description = "模型分类关联ID", example = "3263")
    private String ownerId;

    @Schema(description = "模型名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "模型名称不能为空")
    private String name;

    @Schema(description = "编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "唯一标识编码不能为空")
    @Pattern(regexp = "^[A-Za-z0-9_]+$", message = "唯一编码只能包含字母和数字和下划线")
    private String code;

    @Schema(description = "模型数据保存表名", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "模型数据保存表名不能为空")
    private String tableName;

    @Schema(description = "内容类型", example = "image")
    @NotEmpty(message = "内容类型不能为空")
    private String contentType;

    @Schema(description = "备注", example = "你说的对")
    private String remark;

    @Schema(description = "拷贝模型ID")
    private Long copyId;

}