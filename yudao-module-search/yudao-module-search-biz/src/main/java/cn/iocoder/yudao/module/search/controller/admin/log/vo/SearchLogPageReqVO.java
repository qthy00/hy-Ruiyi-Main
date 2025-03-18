package cn.iocoder.yudao.module.search.controller.admin.log.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 搜索日志分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class SearchLogPageReqVO extends PageParam {

    @Schema(description = "搜索词")
    private String word;

    @Schema(description = "Header:UserAgent")
    private String userAgent;

    @Schema(description = "IP地址")
    private String ip;

    @Schema(description = "Header:Referer")
    private String referer;

    @Schema(description = "搜索客户端类型", example = "2")
    private String clientType;

    @Schema(description = "来源")
    private String source;

    @Schema(description = "属地")
    private String location;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}