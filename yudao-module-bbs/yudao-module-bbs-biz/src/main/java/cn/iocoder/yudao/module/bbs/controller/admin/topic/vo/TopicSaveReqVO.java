package cn.iocoder.yudao.module.bbs.controller.admin.topic.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 论坛话题新增/修改 Request VO")
@Data
public class TopicSaveReqVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "16146")
    private Long id;

    @Schema(description = "话题", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "话题不能为空")
    private String topic;

    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "排序不能为空")
    private Integer sort;

}