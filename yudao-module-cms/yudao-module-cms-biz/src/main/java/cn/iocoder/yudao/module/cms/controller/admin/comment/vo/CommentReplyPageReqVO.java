package cn.iocoder.yudao.module.cms.controller.admin.comment.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 论坛回复分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CommentReplyPageReqVO extends PageParam {

    @Schema(description = "父回复ID", example = "31542")
    private Long pid;

    @Schema(description = "用户唯一ID", example = "29174")
    private String uid;

    @Schema(description = "被回复用户ID", example = "29642")
    private String toUid;

    @Schema(description = "评论ID", example = "27019")
    private Long commentId;

    @Schema(description = "是否为员工")
    private Boolean staff;

    @Schema(description = "图片地址")
    private String media;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "IP地址")
    private String ip;

    @Schema(description = "赞同数", example = "6266")
    private Long likeCount;

    @Schema(description = "不赞同数", example = "9390")
    private Long dislikeCount;

    @Schema(description = "状态 ", example = "1")
    private Integer status;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}