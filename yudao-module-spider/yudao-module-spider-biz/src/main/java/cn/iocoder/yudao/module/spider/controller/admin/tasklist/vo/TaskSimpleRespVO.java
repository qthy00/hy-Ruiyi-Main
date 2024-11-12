package cn.iocoder.yudao.module.spider.controller.admin.tasklist.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author Lilia
 * @Description
 * @date 2024-11-12 17:59
 **/
@Schema(description = "管理后台 - 部门精简信息 Response VO")
@Data
public class TaskSimpleRespVO {

    @Schema(description = "索引id", requiredMode = Schema.RequiredMode.REQUIRED, example = "8066")
    private Long id;


    @Schema(description = "任务名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "好游")
    private String taskName;
}
