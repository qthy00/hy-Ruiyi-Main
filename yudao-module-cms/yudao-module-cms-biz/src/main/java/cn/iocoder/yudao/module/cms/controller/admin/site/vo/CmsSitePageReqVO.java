package cn.iocoder.yudao.module.cms.controller.admin.site.vo;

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
 * @date 2024/4/15 12:13
 **/

@Schema(description = "管理后台 - 网站管理分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsSitePageReqVO extends PageParam {

    @Schema(description = "网站名称", example = "好游科技")
    private String name;

    @Schema(description = "网站链接", example = "https://qthy.cc")
    private String url;

    @Schema(description = "icp信息")
    private String icp;

    @Schema(description = "状态", example = "0")
    private Integer status;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}