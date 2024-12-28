package cn.iocoder.yudao.module.bbs.controller.app.comment.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.checkerframework.checker.units.qual.N;

/**
 * @author Lilia
 * @Description
 * @date 2024-12-21 5:47
 **/
@Schema(description = "用户 APP - 论坛评论查询 Request VO")
@Data
public class AppForumCommentPageReqVO extends PageParam {
    @Schema(description = "帖子ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer postId;

    @Schema(description = "评论ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long commentId;

    @Schema(description = "是否为最新列表")
    private Boolean isNew;
}
