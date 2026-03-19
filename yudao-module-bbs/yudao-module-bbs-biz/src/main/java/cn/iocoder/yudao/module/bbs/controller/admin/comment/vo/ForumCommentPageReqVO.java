package cn.iocoder.yudao.module.bbs.controller.admin.comment.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 论坛评论分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ForumCommentPageReqVO extends PageParam {

    @Schema(description = "用户唯一ID", example = "4908")
    private String uid;

    @Schema(description = "帖子ID", example = "16098")
    private Long postId;

    @Schema(description = "是否为员工")
    private Boolean staff;

    @Schema(description = "话题")
    private String content;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "IP地址")
    private String ip;

    @Schema(description = "状态 10.待审核 20.已发布 110.待审核用户删除 120.已发布用户删除 100010.待审核员工删除 100020.已发布员工删除", example = "2")
    private Integer status;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}