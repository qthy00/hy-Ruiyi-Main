package cn.iocoder.yudao.module.cms.controller.admin.config.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;
/**
 * @author Lilia
 * @Description
 * @date 2024-05-19 4:42
 **/
@Schema(description = "管理后台 - 组合数据分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsSettingsGroupPageReqVO extends PageParam {

    @Schema(description = "分类id", example = "26412")
    private Long cateId;
    @Schema(description = "所属站点id", example = "26412")
    private Long siteId;
    @Schema(description = "数据组名称", example = "赵六")
    private String name;

    @Schema(description = "数据提示")
    private String info;

    @Schema(description = "数据字段", example = "王五")
    private String configName;

    @Schema(description = "数据组字段以及类型（json数据）")
    private String fields;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}