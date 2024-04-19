package cn.iocoder.yudao.module.cms.controller.admin.config.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
/**
 * @author Lilia
 * @Description
 * @date 2024/4/19 22:06
 **/
@Schema(description = "管理后台 - 数据表管理新增/修改 Request VO")
@Data
public class CmsDataTableSaveReqVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "25654")
    private Long id;

    @Schema(description = "模型id", requiredMode = Schema.RequiredMode.REQUIRED, example = "12231")
    private Long modId;

    @Schema(description = "站点id", requiredMode = Schema.RequiredMode.REQUIRED, example = "12231")
    private Long siteId;

    @Schema(description = "数据表名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotEmpty(message = "数据表名不能为空")
    private String tableName;

    @Schema(description = "数据表标识", requiredMode = Schema.RequiredMode.REQUIRED, example = "李四")
    private String name;

    @Schema(description = "是否为默认表", requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean isDefault;

    @Schema(description = "描述", example = "你说的对")
    private String description;

}