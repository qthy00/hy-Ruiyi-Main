package cn.iocoder.yudao.module.cms.controller.admin.comment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - CMS回复新增/修改 Request VO")
@Data
public class CommentSaveReqVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "6945")
    private Long id;

    @Schema(description = "用户唯一ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "6821")
    @NotEmpty(message = "用户唯一ID不能为空")
    private String uid;

    @Schema(description = "帖子ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "5339")
    @NotNull(message = "帖子ID不能为空")
    private Long postId;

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

    @Schema(description = "赞同数", requiredMode = Schema.RequiredMode.REQUIRED, example = "5746")
    @NotNull(message = "赞同数不能为空")
    private Long likeCount;

    @Schema(description = "不赞同数", requiredMode = Schema.RequiredMode.REQUIRED, example = "6272")
    @NotNull(message = "不赞同数不能为空")
    private Long dislikeCount;

    @Schema(description = "回复数", requiredMode = Schema.RequiredMode.REQUIRED, example = "29513")
    @NotNull(message = "回复数不能为空")
    private Long replyCount;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "状态不能为空")
    private Integer status;

}