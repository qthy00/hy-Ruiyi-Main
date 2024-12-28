package cn.iocoder.yudao.module.bbs.controller.app.comment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2024-12-28 6:12
 **/
@Schema(description = "用户 APP - 论坛评论点赞 Request VO")
@Data
public class AppForumCommentLikeReqVO {

    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(description = "类型")
    private String type;

    @Schema(description = "状态")
    private Integer status;
}
