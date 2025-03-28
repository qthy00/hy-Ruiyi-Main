package cn.iocoder.yudao.module.cms.controller.admin.comment.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - CMS回复分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CommentPageReqVO extends PageParam {

    @Schema(description = "评论ID")
    private String commentId;

    @Schema(description = "评论用户ID", example = "2191")
    private Long uid;

    @Schema(description = "评论对象类型", example = "2")
    private String sourceType;

    @Schema(description = "评论对象ID", example = "1205")
    private String sourceId;

    @Schema(description = "评论审核状态", example = "2")
    private Integer auditStatus;



}