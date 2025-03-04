package cn.iocoder.yudao.module.cms.controller.admin.content.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 内容操作记录分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsContentOpLogPageReqVO extends PageParam {

    @Schema(description = "站点ID", example = "11956")
    private Long siteId;

    @Schema(description = "内容ID", example = "1409")
    private Long contentId;

    @Schema(description = "操作方式", example = "2")
    private String type;

    @Schema(description = "操作明细")
    private String details;

    @Schema(description = "操作人类型", example = "2")
    private String operatorType;

    @Schema(description = "操作人")
    private String operator;

    @Schema(description = "日志时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] logTime;

}