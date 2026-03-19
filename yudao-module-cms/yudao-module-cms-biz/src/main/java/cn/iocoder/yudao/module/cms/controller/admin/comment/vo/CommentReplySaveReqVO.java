package cn.iocoder.yudao.module.cms.controller.admin.comment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 评论回复新增 Request VO")
@Data
public class CommentReplySaveReqVO extends CommentSaveReqVO{


    @Schema(description = "评论ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "27019")
    @NotNull(message = "评论ID不能为空")
    private Long commentId;

    @Schema(description = "父回复ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "31542")
    @NotNull(message = "父回复ID不能为空")
    private Long pid;

    @Schema(description = "用户昵称", requiredMode = Schema.RequiredMode.REQUIRED, example = "6821")
    @NotEmpty(message = "用户昵称不能为空")
    private String nickname;

    @Schema(description = "被回复用户", requiredMode = Schema.RequiredMode.REQUIRED, example = "6821")
    @NotEmpty(message = "被回复用户不能为空")
    private String toNickname;


}