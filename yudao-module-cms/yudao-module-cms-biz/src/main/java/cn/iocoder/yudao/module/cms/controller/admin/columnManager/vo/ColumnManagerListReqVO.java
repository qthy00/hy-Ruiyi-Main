package cn.iocoder.yudao.module.cms.controller.admin.columnManager.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * @author 好游-叶福东
 * @date 2024年04月16日 16:23
 *
 *  代码说明：
 *      1.展示列表的视图数据
 *      2.
 */


@Schema(description = "管理后台 - 栏目管理列表 Request VO")
@Data
public class ColumnManagerListReqVO {
    @Schema(description = "所属站点ID")
    private Long siteId;

    @Schema(description = "栏目名称")
    private String name;

    @Schema(description = "是否为终极栏目")
    private Boolean isLast;

    @Schema(description = "是否需要审核")
    private Boolean isChecked;

    @Schema(description = "是否开启评论")
    private Boolean isOpenComment;

    @Schema(description = "是否开放投稿")
    private Boolean isOpenContribute;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}