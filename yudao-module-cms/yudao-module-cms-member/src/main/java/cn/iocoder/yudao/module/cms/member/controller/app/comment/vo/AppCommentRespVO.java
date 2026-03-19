package cn.iocoder.yudao.module.cms.member.controller.app.comment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - CMS回复 Response VO")
@Data
public class AppCommentRespVO implements AbstractCommentLikeVO, AbstractCommentUserVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "6945")
    private Long id;

    @Schema(description = "用户唯一ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "6821")
    private Long uid;

    @Schema(description = "用户头像", requiredMode = Schema.RequiredMode.REQUIRED)

    private String avatar;

    @Schema(description = "用户昵称", requiredMode = Schema.RequiredMode.REQUIRED, example = "赵六")
    private String nickname;

    @Schema(description = "信息ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "5339")
    private Long postId;

    @Schema(description = "图片地址", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> media;

    @Schema(description = "评论内容", requiredMode = Schema.RequiredMode.REQUIRED)
    private String content;

    @Schema(description = "IP地址", requiredMode = Schema.RequiredMode.REQUIRED)
    private String ip;

    @Schema(description = "属地", requiredMode = Schema.RequiredMode.REQUIRED)
    private String area;

    @Schema(description = "赞同数", requiredMode = Schema.RequiredMode.REQUIRED, example = "5746")
    private Long likeCount;

    @Schema(description = "当前用户是否点赞", requiredMode = Schema.RequiredMode.REQUIRED, example = "31542")
    private Boolean likedByCurrentUser;

    @Schema(description = "不赞同数", requiredMode = Schema.RequiredMode.REQUIRED, example = "6272")
    private Long dislikeCount;

    @Schema(description = "当前用户是否点踩", requiredMode = Schema.RequiredMode.REQUIRED, example = "31542")
    private Boolean dislikedByCurrentUser;

    @Schema(description = "回复数", requiredMode = Schema.RequiredMode.REQUIRED, example = "29513")
    private Long replyCount;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

    @Schema(description = "回复列表")
    private List<AppCommentReplyRespVO> replyList;

    @Override
    public void setLikedByCurrentUser(boolean liked) {
        this.likedByCurrentUser = liked;
    }

    @Override
    public void setDislikedByCurrentUser(boolean disliked) {
        this.dislikedByCurrentUser = disliked;
    }

    @Override
    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    @Override
    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }
}