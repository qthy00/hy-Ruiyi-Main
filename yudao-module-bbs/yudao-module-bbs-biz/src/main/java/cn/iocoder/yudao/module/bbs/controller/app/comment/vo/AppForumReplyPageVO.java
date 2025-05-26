package cn.iocoder.yudao.module.bbs.controller.app.comment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author Lilia
 * @Description
 * @date 2024-12-21 5:33
 **/
@Schema(description = "用户 APP - 回复列表 Resp VO")
@Data
public class AppForumReplyPageVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "评论ID")
    private Long commentId;

    @Schema(description = "评论ID")
    private Long pid;

    @Schema(description = "唯一用户ID")
    private String uid;

    @Schema(description = "用户昵称", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    private String nickname;

    @Schema(description = "用户昵称")
    private String toUserName;

    @Schema(description = "用户头像")
    private String avatar;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "媒体")
    private String media;

    @Schema(description = "赞同量")
    private Integer likeCount;

    @Schema(description = "地区")
    private String area;

    @Schema(description = "发布时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

    @Schema(description = "是否已点赞同")
    private Boolean isLiked;

    @Schema(description = "是否已点反对")
    private Boolean isDisliked;

}
