package cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 广告分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsAdvertisementPageReqVO extends PageParam {

    @Schema(description = "所属站点ID", example = "23466")
    private Long siteId;

    @Schema(description = "所属广告位ID", example = "29807")
    private Long adSpaceId;

    @Schema(description = "类型", example = "2")
    private String type;

    @Schema(description = "名称", example = "王五")
    private String name;

    @Schema(description = "权重")
    private Integer weight;

    @Schema(description = "关键词")
    private String keywords;

    @Schema(description = "状态", example = "1")
    private Boolean status;

    @Schema(description = "上线时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] onlineDate;

    @Schema(description = "下线时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] offlineDate;

    @Schema(description = "跳转地址", example = "https://www.qthy.cc")
    private String redirectUrl;

    @Schema(description = "素材地址")
    private String resourcePath;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

    @Schema(description = "备注", example = "你说的对")
    private String remark;

}