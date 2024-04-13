package cn.iocoder.yudao.module.cms.controller.admin.comment.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 用户评论分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsCommentPageReqVO extends PageParam {

    @Schema(description = "评价人的用户编号，关联 MemberUserDO 的 id 编号", example = "30978")
    private Long userId;

    @Schema(description = "评价人名称", example = "赵六")
    private String userNickname;

    @Schema(description = "是否匿名")
    private Boolean anonymous;

    @Schema(description = "是否可见，true:显示false:隐藏")
    private Boolean visible;

    @Schema(description = "评论内容")
    private String content;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

    @Schema(description = "归属网站id", example = "24571")
    private Long webId;

}