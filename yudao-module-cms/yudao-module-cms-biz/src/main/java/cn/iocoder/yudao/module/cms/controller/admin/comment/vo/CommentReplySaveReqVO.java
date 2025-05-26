package cn.iocoder.yudao.module.cms.controller.admin.comment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 论坛回复新增/修改 Request VO")
@Data
public class CommentReplySaveReqVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "18768")
    private Long id;

    @Schema(description = "父回复ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "31542")
    @NotNull(message = "父回复ID不能为空")
    private Long pid;

    @Schema(description = "用户唯一ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "29174")
    @NotEmpty(message = "用户唯一ID不能为空")
    private String uid;

    @Schema(description = "被回复用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "29642")
    @NotEmpty(message = "被回复用户ID不能为空")
    private String toUid;

    @Schema(description = "评论ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "27019")
    @NotNull(message = "评论ID不能为空")
    private Long commentId;

    @Schema(description = "是否为员工", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否为员工不能为空")
    private Boolean staff;

    @Schema(description = "图片地址", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "图片地址不能为空")
    private String media;

    @Schema(description = "内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "内容不能为空")
    private String content;

    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "排序不能为空")
    private Integer sort;

    @Schema(description = "IP地址", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "IP地址不能为空")
    private String ip;

    @Schema(description = "赞同数", requiredMode = Schema.RequiredMode.REQUIRED, example = "6266")
    @NotNull(message = "赞同数不能为空")
    private Long likeCount;

    @Schema(description = "不赞同数", requiredMode = Schema.RequiredMode.REQUIRED, example = "9390")
    @NotNull(message = "不赞同数不能为空")
    private Long dislikeCount;

    @Schema(description = "状态 ", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态 不能为空")
    private Integer status;

}