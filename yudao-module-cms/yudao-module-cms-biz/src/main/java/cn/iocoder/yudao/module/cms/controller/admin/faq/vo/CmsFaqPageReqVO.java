package cn.iocoder.yudao.module.cms.controller.admin.faq.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 常见问题分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsFaqPageReqVO extends PageParam {

    @Schema(description = "站点ID")
    private Long siteId;

    @Schema(description = "状态", example = "1")
    private Integer status;

    @Schema(description = "问题标题")
    private String question;

    @Schema(description = "问题解答内容")
    private String answer;

    @Schema(description = "问题分类")
    private Integer category;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}