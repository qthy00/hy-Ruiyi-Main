package cn.iocoder.yudao.module.bbs.controller.app.topic.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.checkerframework.checker.units.qual.A;

/**
 * @author Lilia
 * @Description
 * @date 2024-12-12 3:09
 **/
@Schema(description = "用户 APP - 论坛话题简单列表 Response VO")
@Data
public class AppTopicSimpleRespVO {
    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "16146")
    private Long id;

    @Schema(description = "话题", requiredMode = Schema.RequiredMode.REQUIRED)
    private String topic;

    @Schema(description = "浏览量", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long viewCount;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer status;

}
