package cn.iocoder.yudao.module.spider.controller.admin.publish.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 发布规则分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class SpiderPublishPageReqVO extends PageParam {

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

    @Schema(description = "关联任务id")
    private Integer taskIds;

    @Schema(description = "发布名称", example = "芋艿")
    private String name;

    @Schema(description = "发布模型：1数据库、2web接口、3本地文件")
    private Integer model;

    @Schema(description = "是否为默认数据源")
    private Boolean defaultDb;

    @Schema(description = "状态", example = "1")
    private Boolean status;

    @Schema(description = "参数数组")
    private String properties;

    @Schema(description = "数据源配置ID", example = "20652")
    private Integer dataSourceConfigId;

    @Schema(description = "数据表名", example = "芋艿")
    private String tableName;

    @Schema(description = "文件类型", example = "1")
    private Integer fileType;

}