package cn.iocoder.yudao.module.bbs.controller.admin.post.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 论坛帖子 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ForumPostRespVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "32502")
    @ExcelProperty("索引ID")
    private Long id;

    @Schema(description = "用户名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @ExcelProperty("用户名")
    private String userName;

    @Schema(description = "用户唯一码", requiredMode = Schema.RequiredMode.REQUIRED, example = "12003")
    @ExcelProperty("用户唯一码")
    private String uid;

    @Schema(description = "投票id", requiredMode = Schema.RequiredMode.REQUIRED, example = "6300")
    @ExcelProperty("投票id")
    private Long voteId;

    @Schema(description = "话题ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "22412")
    @ExcelProperty("话题ID")
    private Long topicId;

    @Schema(description = "是否允许评论", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否允许评论")
    private Boolean allow;

    @Schema(description = "是否精华", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否精华")
    private Boolean essence;

    @Schema(description = "是否置顶", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否置顶")
    private Boolean top;

    @Schema(description = "帖子类型：0 图文 ，1文章，2视频 ，3投票", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("帖子类型：0 图文 ，1文章，2视频 ，3投票")
    private Integer type;

    @Schema(description = "评论总数", requiredMode = Schema.RequiredMode.REQUIRED, example = "964")
    @ExcelProperty("评论总数")
    private Long commentCount;

    @Schema(description = "查看总数", requiredMode = Schema.RequiredMode.REQUIRED, example = "12151")
    @ExcelProperty("查看总数")
    private Long viewCount;

    @Schema(description = "标题", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("标题")
    private String title;

    @Schema(description = "内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("内容")
    private String content;

    @Schema(description = "IP地址", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("IP地址")
    private String ip;

    @Schema(description = "是否为员工", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否为员工")
    private Boolean staff;

    @Schema(description = "媒体文件", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("媒体文件")
    private String media;

    @Schema(description = "状态 10.待审核 20.已发布 110.待审核删除 120.已发布删除", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("状态 10.待审核 20.已发布 110.待审核删除 120.已发布删除")
    private Integer status;

    @Schema(description = "摘要", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("摘要")
    private String summary;

    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("排序")
    private Integer sort;

    @Schema(description = "发红包Id", requiredMode = Schema.RequiredMode.REQUIRED, example = "10709")
    @ExcelProperty("发红包Id")
    private String redEnvelopeId;

    @Schema(description = "是否使用Markdown", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否使用Markdown")
    private Boolean markdown;

    @Schema(description = "Markdown内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("Markdown内容")
    private String markdownContent;

    @Schema(description = "权重", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("权重")
    private Double weight;

    @Schema(description = "地址", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("地址")
    private String address;

    @Schema(description = "经度", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("经度")
    private Double longitude;

    @Schema(description = "纬度", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("纬度")
    private Double latitude;

    @Schema(description = "最后回复时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("最后回复时间")
    private LocalDateTime lastReplyTime;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "收藏量", requiredMode = Schema.RequiredMode.REQUIRED, example = "10815")
    @ExcelProperty("收藏量")
    private Integer favoriteCount;

    @Schema(description = "点赞量", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("点赞量")
    private Integer like;

    @Schema(description = "不赞同量", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("不赞同量")
    private Integer dislike;

}