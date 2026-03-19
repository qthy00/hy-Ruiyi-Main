package cn.iocoder.yudao.module.bbs.controller.app.comment.vo;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024-12-21 5:25
 **/
@Schema(description = "用户 APP - 评论列表 Resp VO")
@Data
public class AppForumCommentPageVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "唯一用户ID")
    private String uid;

    @Schema(description = "用户昵称", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    private String nickname;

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

    @Schema(description = "回复数量")
    private Long replyCount;

    @Schema(description = "回复列表")
    private List<AppForumReplyPageVO> replies;

    @Schema(description = "是否已点赞同")
    private Boolean isLiked;

    @Schema(description = "是否已点反对")
    private Boolean isDisliked;

}
