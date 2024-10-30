package cn.iocoder.yudao.module.spider.controller.admin.tasklog.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 采集记录新增/修改 Request VO")
@Data
public class TaskLogSaveReqVO {

    @Schema(description = "索引id", requiredMode = Schema.RequiredMode.REQUIRED, example = "12781")
    private Integer id;

    @Schema(description = "任务id", requiredMode = Schema.RequiredMode.REQUIRED, example = "17443")
    @NotNull(message = "任务id不能为空")
    private Integer taskId;

    @Schema(description = "目标url地址", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://www.qthy.cc")
    @NotEmpty(message = "目标url地址不能为空")
    private String url;

    @Schema(description = "是否已采集-0则未采集，1则已采集", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否已采集-0则未采集，1则已采集不能为空")
    private Integer collected;

    @Schema(description = "是否已发布-0则未发布，1则已发布", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否已发布-0则未发布，1则已发布不能为空")
    private Integer published;

    @Schema(description = "采集具体数据-json", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "采集具体数据-json不能为空")
    private String data;

}