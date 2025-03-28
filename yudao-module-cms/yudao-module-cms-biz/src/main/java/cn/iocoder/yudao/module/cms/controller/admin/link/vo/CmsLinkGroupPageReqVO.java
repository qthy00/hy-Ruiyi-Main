package cn.iocoder.yudao.module.cms.controller.admin.link.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 友链分组分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsLinkGroupPageReqVO extends PageParam {

    @Schema(description = "所属站点ID", example = "607")
    private Long siteId;

    @Schema(description = "分组名称", example = "赵六")
    private String name;

    @Schema(description = "分组编码")
    private String code;

}