package cn.iocoder.yudao.module.spider.controller.admin.task.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author Lilia
 * @Description
 * @date 2024-10-04 6:37
 **/
@Schema(description = "管理后台 - Spider任务采集规则测试实例 Response VO")
@Data
public class SpiderTaskTestRespVO {

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

    @Schema(description = "索引id", requiredMode = Schema.RequiredMode.REQUIRED, example = "8066")
    private Integer id;
}
