package cn.iocoder.yudao.module.bbs.controller.admin.post.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 论坛帖子新增/修改 Request VO")
@Data
public class ForumPostSaveReqVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "32502")
    private Long id;

    @Schema(description = "用户名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotEmpty(message = "用户名不能为空")
    private String userName;

    @Schema(description = "用户唯一码", requiredMode = Schema.RequiredMode.REQUIRED, example = "12003")
    @NotEmpty(message = "用户唯一码不能为空")
    private String uid;

    @Schema(description = "投票id", requiredMode = Schema.RequiredMode.REQUIRED, example = "6300")
    @NotNull(message = "投票id不能为空")
    private Long voteId;

    @Schema(description = "话题ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "22412")
    @NotNull(message = "话题ID不能为空")
    private Long topicId;

    @Schema(description = "是否允许评论", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否允许评论不能为空")
    private Boolean allow;

    @Schema(description = "是否精华", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否精华不能为空")
    private Boolean essence;

    @Schema(description = "是否置顶", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否置顶不能为空")
    private Boolean top;

    @Schema(description = "帖子类型：0 图文 ，1文章，2视频 ，3投票", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "帖子类型：0 图文 ，1文章，2视频 ，3投票不能为空")
    private Integer type;

    @Schema(description = "评论总数", requiredMode = Schema.RequiredMode.REQUIRED, example = "964")
    @NotNull(message = "评论总数不能为空")
    private Long commentCount;

    @Schema(description = "查看总数", requiredMode = Schema.RequiredMode.REQUIRED, example = "12151")
    @NotNull(message = "查看总数不能为空")
    private Long viewCount;

    @Schema(description = "标题", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "标题不能为空")
    private String title;

    @Schema(description = "内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "内容不能为空")
    private String content;

    @Schema(description = "IP地址", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "IP地址不能为空")
    private String ip;

    @Schema(description = "是否为员工", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否为员工不能为空")
    private Boolean staff;

    @Schema(description = "媒体文件", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "媒体文件不能为空")
    private String media;

    @Schema(description = "状态 10.待审核 20.已发布 110.待审核删除 120.已发布删除", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态 10.待审核 20.已发布 110.待审核删除 120.已发布删除不能为空")
    private Integer status;

    @Schema(description = "摘要", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "摘要不能为空")
    private String summary;

    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "排序不能为空")
    private Integer sort;

    @Schema(description = "发红包Id", requiredMode = Schema.RequiredMode.REQUIRED, example = "10709")
    @NotEmpty(message = "发红包Id不能为空")
    private String redEnvelopeId;

    @Schema(description = "是否使用Markdown", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否使用Markdown不能为空")
    private Boolean markdown;

    @Schema(description = "Markdown内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "Markdown内容不能为空")
    private String markdownContent;

    @Schema(description = "权重", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "权重不能为空")
    private Double weight;

    @Schema(description = "地址", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "地址不能为空")
    private String address;

    @Schema(description = "经度", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "经度不能为空")
    private Double longitude;

    @Schema(description = "纬度", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "纬度不能为空")
    private Double latitude;

    @Schema(description = "最后回复时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "最后回复时间不能为空")
    private LocalDateTime lastReplyTime;

    @Schema(description = "收藏量", requiredMode = Schema.RequiredMode.REQUIRED, example = "10815")
    @NotNull(message = "收藏量不能为空")
    private Integer favoriteCount;

    @Schema(description = "点赞量", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "点赞量不能为空")
    private Integer like;

    @Schema(description = "不赞同量", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "不赞同量不能为空")
    private Integer dislike;

}