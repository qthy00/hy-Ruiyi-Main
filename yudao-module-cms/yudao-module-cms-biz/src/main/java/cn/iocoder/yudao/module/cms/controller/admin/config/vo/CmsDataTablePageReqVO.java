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
 * @date 2024/4/19 22:32
 **/
@Schema(description = "管理后台 - 数据表管理分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsDataTablePageReqVO extends PageParam {
    @Schema(description = "站点Id")
    private Long siteId;

    @Schema(description = "数据表名", example = "张三")
    private String tableName;

    @Schema(description = "数据表标识", example = "李四")
    private String name;

}