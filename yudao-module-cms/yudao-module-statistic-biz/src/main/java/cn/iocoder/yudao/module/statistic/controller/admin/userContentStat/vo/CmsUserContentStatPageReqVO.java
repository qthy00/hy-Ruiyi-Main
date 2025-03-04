package cn.iocoder.yudao.module.statistic.controller.admin.userContentStat.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 后台用户内容统计数据分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsUserContentStatPageReqVO extends PageParam {

    @Schema(description = "站点ID", example = "7391")
    private Long siteId;

    @Schema(description = "用户ID", example = "28347")
    private Long userId;

    @Schema(description = "用户名", example = "王五")
    private String userName;

    @Schema(description = "初稿内容数")
    private Integer draftTotal;

    @Schema(description = "待发布内容数")
    private Integer toPublishTotal;

    @Schema(description = "已发布内容数")
    private Integer publishedTotal;

    @Schema(description = "已下线内容数")
    private Integer offlineTotal;

    @Schema(description = "重新编辑内容数")
    private Integer editingTotal;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}