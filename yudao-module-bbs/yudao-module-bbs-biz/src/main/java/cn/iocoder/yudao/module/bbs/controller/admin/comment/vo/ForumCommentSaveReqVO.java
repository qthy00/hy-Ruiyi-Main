package cn.iocoder.yudao.module.bbs.controller.admin.comment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
/**
 * @author Lilia
 * @Description
 * @date 2024-12-23 14:29
 **/
@Schema(description = "管理后台 - 论坛评论新增/修改 Request VO")
@Data
public class ForumCommentSaveReqVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "8176")
    private Long id;

    @Schema(description = "用户唯一ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "4908")
    @NotEmpty(message = "用户唯一ID不能为空")
    private String uid;

    @Schema(description = "帖子ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "16098")
    @NotNull(message = "帖子ID不能为空")
    private Long postId;

    @Schema(description = "话题", requiredMode = Schema.RequiredMode.REQUIRED)
    private String content;

    @Schema(description = "媒体", requiredMode = Schema.RequiredMode.REQUIRED)
    private String media;

}