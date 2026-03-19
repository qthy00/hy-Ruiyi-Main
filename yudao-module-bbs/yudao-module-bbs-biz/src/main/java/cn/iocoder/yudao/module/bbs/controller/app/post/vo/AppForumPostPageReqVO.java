package cn.iocoder.yudao.module.bbs.controller.app.post.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2024-12-12 0:37
 **/
@Schema(description = "用户 APP - 论坛帖子查询 Request VO")
@Data
public class AppForumPostPageReqVO extends PageParam {

    @Schema(description = "话题ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer topicId;

    @Schema(description = "是否为最新列表")
    private Boolean isNew;

    @Schema(description = "是否为关注列表")
    private Boolean isFollow;
}
