package cn.iocoder.yudao.module.cms.controller.admin.comment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - CMS回复点赞新增/修改 Request VO")
@Data
public class CommentLikeSaveReqVO {

    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "7357")
    private Long id;

    @Schema(description = "评论ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "30797")
    @NotNull(message = "评论ID不能为空")
    private Long commentId;

    @Schema(description = "点赞用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "8556")
    @NotNull(message = "点赞用户ID不能为空")
    private Long uid;

}