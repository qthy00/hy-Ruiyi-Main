package cn.iocoder.yudao.module.member.controller.admin.expconfig.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 指定行为，获取奖励配置表新增/修改 Request VO")
@Data
public class ExpConfigSaveReqVO {

    @Schema(description = "索引", requiredMode = Schema.RequiredMode.REQUIRED, example = "18468")
    private Long id;

    @Schema(description = "操作项唯一标识", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotEmpty(message = "操作项唯一标识不能为空")
    private String opType;

    @Schema(description = "等级类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotEmpty(message = "等级类型不能为空")
    private String levelType;

    @Schema(description = "经验值", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "经验值不能为空")
    private Integer exp;

    @Schema(description = "每日经验值生效次数上限", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "每日经验值生效次数上限不能为空")
    private Integer dayLimit;

    @Schema(description = "总经验值生效次数上限", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "总经验值生效次数上限不能为空")
    private Integer totalLimit;

    @Schema(description = "备忘")
    private String text;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    private Boolean status;

    @Schema(description = "删除时间")
    private LocalDateTime deletedTime;

}