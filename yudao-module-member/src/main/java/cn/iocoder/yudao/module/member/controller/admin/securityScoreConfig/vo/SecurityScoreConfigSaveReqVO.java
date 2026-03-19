package cn.iocoder.yudao.module.member.controller.admin.securityScoreConfig.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 账户安全等级分值配置新增/修改 Request VO")
@Data
public class SecurityScoreConfigSaveReqVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "12111")
    private Long id;

    @Schema(description = "配置项编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "配置项编码不能为空")
    private String code;

    @Schema(description = "是否启用", requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean enabled;

    @Schema(description = "配置项名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "赵六")
    @NotEmpty(message = "配置项名称不能为空")
    private String name;

    @Schema(description = "分值", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "分值不能为空")
    private Integer score;

    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer sort;

    @Schema(description = "备注", requiredMode = Schema.RequiredMode.REQUIRED, example = "你说的对")
    private String remark;

}