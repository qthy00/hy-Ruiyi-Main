package cn.iocoder.yudao.module.cms.controller.admin.resource.vo;

import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - CMS素材库分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsResourcePageReqVO extends PageParam {

    @Schema(description = "站点id", example = "15758")
    private Long siteId;

    @Schema(description = "资源类型", example = "1")
    private String resourceType;

    @Schema(description = "资源名称", example = "芋艿")
    private String name;

    @Schema(description = "是否为自己的素材")
    private Boolean owner;

    @Schema(description = "用户ID")
    private String creator;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}