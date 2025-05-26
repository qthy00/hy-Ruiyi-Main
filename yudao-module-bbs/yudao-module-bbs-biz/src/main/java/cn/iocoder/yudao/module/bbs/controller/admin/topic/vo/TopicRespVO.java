package cn.iocoder.yudao.module.bbs.controller.admin.topic.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 论坛话题 Response VO")
@Data
@ExcelIgnoreUnannotated
public class TopicRespVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "16146")
    @ExcelProperty("索引ID")
    private Long id;

    @Schema(description = "话题", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("话题")
    private String topic;

    @Schema(description = "虚拟浏览量", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long virtualView;

    @Schema(description = "浏览量", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long viewCount;

    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("排序")
    private Integer sort;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}