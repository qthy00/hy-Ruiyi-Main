package cn.iocoder.yudao.module.cms.controller.admin.comment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import jakarta.validation.constraints.*;

import java.util.List;

@Schema(description = "管理后台 - CMS新增虚拟评论 Request VO")
@Data
public class CommentSaveReqVO {


    @Schema(description = "用户昵称", requiredMode = Schema.RequiredMode.REQUIRED, example = "6821")
    @NotEmpty(message = "用户昵称不能为空")
    private String nickname;

    @Schema(description = "信息ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "5339")
    @NotNull(message = "信息ID不能为空")
    private Long postId;

    @Schema(description = "图片地址", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> media;

    @Schema(description = "评论内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "评论内容不能为空")
    private String content;

    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer sort;

    @Schema(description = "赞同数", requiredMode = Schema.RequiredMode.REQUIRED, example = "5746")
    private Long likeCount;

    @Schema(description = "不赞同数", requiredMode = Schema.RequiredMode.REQUIRED, example = "6272")
    private Long dislikeCount;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "状态不能为空")
    private Integer status;

}