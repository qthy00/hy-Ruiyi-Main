package cn.iocoder.yudao.module.search.controller.admin.stat.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 搜索词小时统计数据分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class SearchWordHourStatPageReqVO extends PageParam {

    @Schema(description = "统计周期，格式：yyyyMMddHH")
    private String hour;

    @Schema(description = "搜索词ID", example = "30286")
    private Long wordId;

    @Schema(description = "搜索词（冗余）")
    private String word;

    @Schema(description = "检索次数", example = "20835")
    private Long searchCount;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}