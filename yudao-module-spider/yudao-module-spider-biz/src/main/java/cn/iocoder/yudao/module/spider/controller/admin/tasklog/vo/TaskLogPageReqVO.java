package cn.iocoder.yudao.module.spider.controller.admin.tasklog.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 采集记录分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class TaskLogPageReqVO extends PageParam {

    @Schema(description = "任务id", example = "17443")
    private Integer taskId;

    @Schema(description = "目标url地址", example = "https://www.qthy.cc")
    private String url;

    @Schema(description = "是否已采集-0则未采集，1则已采集")
    private Integer collected;

    @Schema(description = "是否已发布-0则未发布，1则已发布")
    private Integer published;

    @Schema(description = "采集具体数据-json")
    private String data;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}