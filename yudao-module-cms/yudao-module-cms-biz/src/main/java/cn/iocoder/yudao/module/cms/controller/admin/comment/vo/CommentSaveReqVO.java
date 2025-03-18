package cn.iocoder.yudao.module.cms.controller.admin.comment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - CMS回复新增/修改 Request VO")
@Data
public class CommentSaveReqVO {

    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "29151")
    private Long id;

    @Schema(description = "评论用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "2191")
    @NotNull(message = "评论用户ID不能为空")
    private Long uid;

    @Schema(description = "父级评论ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "23393")
    @NotNull(message = "父级评论ID不能为空")
    private Long parentId;

    @Schema(description = "回复用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "8642")
    @NotNull(message = "回复用户ID不能为空")
    private Long replyUid;

    @Schema(description = "回复数", requiredMode = Schema.RequiredMode.REQUIRED, example = "16313")
    @NotNull(message = "回复数不能为空")
    private Integer replyCount;

    @Schema(description = "评论对象类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotEmpty(message = "评论对象类型不能为空")
    private String sourceType;

    @Schema(description = "评论对象ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1205")
    @NotEmpty(message = "评论对象ID不能为空")
    private String sourceId;

    @Schema(description = "评论内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "评论内容不能为空")
    private String content;

    @Schema(description = "评论点赞数", requiredMode = Schema.RequiredMode.REQUIRED, example = "7703")
    @NotNull(message = "评论点赞数不能为空")
    private Integer likeCount;

    @Schema(description = "评论审核状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "评论审核状态不能为空")
    private Integer auditStatus;

    @Schema(description = "IP地址", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "IP地址不能为空")
    private String ip;

    @Schema(description = "属地")
    private String location;

    @Schema(description = "客户端类型", example = "1")
    private String clientType;

    @Schema(description = "User-Agent")
    private String userAgent;

}