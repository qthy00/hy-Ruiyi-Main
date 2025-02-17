package cn.iocoder.yudao.module.cms.controller.admin.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.modelfield.CmsModelFieldDO;

@Schema(description = "管理后台 - 内容模型新增/修改 Request VO")
@Data
public class CmsModelSaveReqVO {

    @Schema(description = "模型ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "7453")
    private Long id;

    @Schema(description = "模型分类", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotEmpty(message = "模型分类不能为空")
    private String ownerType;

    @Schema(description = "模型分类关联ID", example = "3263")
    private String ownerId;

    @Schema(description = "模型名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "赵六")
    @NotEmpty(message = "模型名称不能为空")
    private String name;

    @Schema(description = "唯一标识编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "唯一标识编码不能为空")
    private String code;

    @Schema(description = "模型数据保存表名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotEmpty(message = "模型数据保存表名不能为空")
    private String tableName;

    @Schema(description = "备注", example = "你说的对")
    private String remark;

    @Schema(description = "内容模型字段列表")
    private List<CmsModelFieldDO> modelFields;

}