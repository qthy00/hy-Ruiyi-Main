package cn.iocoder.yudao.module.bbs.controller.admin.post.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 论坛帖子分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ForumPostPageReqVO extends PageParam {

    @Schema(description = "用户名", example = "张三")
    private String userName;

    @Schema(description = "用户唯一码", example = "12003")
    private String uid;

    @Schema(description = "投票id", example = "6300")
    private Long voteId;

    @Schema(description = "话题ID", example = "22412")
    private Long topicId;

    @Schema(description = "是否允许评论")
    private Boolean allow;

    @Schema(description = "是否精华")
    private Boolean essence;

    @Schema(description = "是否置顶")
    private Boolean top;

    @Schema(description = "帖子类型：0 图文 ，1文章，2视频 ，3投票", example = "2")
    private Integer type;

    @Schema(description = "评论总数", example = "964")
    private Long commentCount;

    @Schema(description = "查看总数", example = "12151")
    private Long viewCount;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "IP地址")
    private String ip;

    @Schema(description = "是否为员工")
    private Boolean staff;

    @Schema(description = "媒体文件")
    private String media;

    @Schema(description = "状态 10.待审核 20.已发布 110.待审核删除 120.已发布删除", example = "1")
    private Integer status;

    @Schema(description = "摘要")
    private String summary;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "发红包Id", example = "10709")
    private String redEnvelopeId;

    @Schema(description = "是否使用Markdown")
    private Boolean markdown;

    @Schema(description = "Markdown内容")
    private String markdownContent;

    @Schema(description = "权重")
    private Double weight;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "经度")
    private Double longitude;

    @Schema(description = "纬度")
    private Double latitude;

    @Schema(description = "最后回复时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] lastReplyTime;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

    @Schema(description = "收藏量", example = "10815")
    private Integer favoriteCount;

    @Schema(description = "点赞量")
    private Integer like;

    @Schema(description = "不赞同量")
    private Integer dislike;

}