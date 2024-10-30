package cn.iocoder.yudao.module.spider.controller.admin.tasklog.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 采集记录 Response VO")
@Data
@ExcelIgnoreUnannotated
public class TaskLogRespVO {

    @Schema(description = "索引id", requiredMode = Schema.RequiredMode.REQUIRED, example = "12781")
    @ExcelProperty("索引id")
    private Integer id;

    @Schema(description = "任务id", requiredMode = Schema.RequiredMode.REQUIRED, example = "17443")
    @ExcelProperty("任务id")
    private Integer taskId;

    @Schema(description = "目标url地址", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://www.qthy.cc")
    @ExcelProperty("目标url地址")
    private String url;

    @Schema(description = "是否已采集-0则未采集，1则已采集", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否已采集-0则未采集，1则已采集")
    private Integer collected;

    @Schema(description = "是否已发布-0则未发布，1则已发布", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否已发布-0则未发布，1则已发布")
    private Integer published;

    @Schema(description = "采集具体数据-json", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("采集具体数据-json")
    private String data;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}