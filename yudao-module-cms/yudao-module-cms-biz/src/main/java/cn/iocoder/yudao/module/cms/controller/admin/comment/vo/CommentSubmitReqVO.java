package cn.iocoder.yudao.module.cms.controller.admin.comment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/5/31 22:58
 **/
@Schema(description = "用户APP - CMS评论回复提交 Request VO")
@Data
public class CommentSubmitReqVO {

    @Schema(description = "评论内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "评论内容不能为空")
    private String content;

    @Schema(description = "信息ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "5339")
    @NotNull(message = "信息ID不能为空")
    private Long dataId;

    @Schema(description = "信息类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "信息类型不能为空")
    private String dataType;

    @Schema(description = "父级评论ID", example = "1")
    private Long pid;

    @Schema(description = "用户id", example = "1")
    private Long uid;

    @Schema(description = "被回复用户id", example = "1")
    private Long toUid;

    @Schema(description = "评论ID", example = "1")
    private Long commentId;

    @Schema(description = "站点ID", example = "1")
    private Long siteId;

    @Schema(description = "图片地址", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> media;
}
