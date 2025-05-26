package cn.iocoder.yudao.module.bbs.controller.admin.topic.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
/**
 * @author Lilia
 * @Description
 * @date 2024-12-11 2:18
 **/
@Schema(description = "管理后台 - 论坛话题新增/修改 Request VO")
@Data
public class TopicSaveReqVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "16146")
    private Long id;

    @Schema(description = "话题", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "话题不能为空")
    private String topic;

    @Schema(description = "描述", requiredMode = Schema.RequiredMode.REQUIRED)
    private String description;

    @Schema(description = "虚拟浏览量", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long virtualView;

    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer sort;

}