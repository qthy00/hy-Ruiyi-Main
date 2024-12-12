package cn.iocoder.yudao.module.bbs.controller.app.topic.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author Lilia
 * @Description
 * @date 2024-12-11 23:32
 **/
@Schema(description = "用户 APP - 论坛话题 Response VO")
@Data
public class AppTopicRespVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "16146")
    private Long id;

    @Schema(description = "话题", requiredMode = Schema.RequiredMode.REQUIRED)
    private String topic;

    @Schema(description = "描述", requiredMode = Schema.RequiredMode.REQUIRED)
    private String description;

    @Schema(description = "浏览量", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long viewCount;

    @Schema(description = "相关帖子量", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long postCount;

}
