package cn.iocoder.yudao.module.cms.controller.admin.comment.vo;

import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - CMS回复分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsCommentPageReqVO extends PageParam {

    @Schema(description = "用户唯一ID", example = "6821")
    private Long uid;

    @Schema(description = "帖子ID", example = "5339")
    private Long postId;

    @Schema(description = "评论ID", example = "5339")
    private Long commentId;

    @Schema(description = "站点ID", example = "5339")
    private Long siteId;

    @Schema(description = "是否为员工")
    private Boolean staff;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "状态", example = "2")
    private List<Integer> status;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}