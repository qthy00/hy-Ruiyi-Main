package cn.iocoder.yudao.module.cms.controller.admin.siteProperty.vo;

import jakarta.validation.constraints.NotEmpty;
import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 站点自定义属性分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsSitePropertyPageReqVO extends PageParam {

    @Schema(description = "站点ID", example = "32146")
    private Long siteId;

    @Schema(description = "属性值")
    private String categoryId;

    @Schema(description = "属性名称", example = "赵六")
    private String propName;

    @Schema(description = "属性编码")
    private String propCode;

}