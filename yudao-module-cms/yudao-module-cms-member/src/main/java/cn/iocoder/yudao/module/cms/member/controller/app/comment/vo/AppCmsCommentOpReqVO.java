package cn.iocoder.yudao.module.cms.member.controller.app.comment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;

@Schema(description = "用户 APP - CMS评论操作 Request VO")
@Data
@ToString(callSuper = true)
public class AppCmsCommentOpReqVO {

    @Schema(description = "ID", example = "6821")
    @NotNull
    private Long id;

    @Schema(description = "类型")
    @NotNull
    private String type;

    @Schema(description = "数据ID")
    @NotNull
    private Boolean status;

}