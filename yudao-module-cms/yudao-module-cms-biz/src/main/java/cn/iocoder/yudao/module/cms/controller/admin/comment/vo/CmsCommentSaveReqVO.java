package cn.iocoder.yudao.module.cms.controller.admin.comment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 用户评论新增/修改 Request VO")
@Data
public class CmsCommentSaveReqVO {

    @Schema(description = "索引id", requiredMode = Schema.RequiredMode.REQUIRED, example = "22033")
    private Long id;

    @Schema(description = "评价人的用户编号，关联 MemberUserDO 的 id 编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "30978")
    @NotNull(message = "评价人的用户编号，关联 MemberUserDO 的 id 编号不能为空")
    private Long userId;

    @Schema(description = "评价人名称", example = "赵六")
    private String userNickname;

    @Schema(description = "评价人头像")
    private String userAvatar;

    @Schema(description = "是否匿名", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否匿名不能为空")
    private Boolean anonymous;

    @Schema(description = "是否可见，true:显示false:隐藏")
    private Boolean visible;

    @Schema(description = "关联信息id", requiredMode = Schema.RequiredMode.REQUIRED, example = "8860")
    @NotNull(message = "关联信息id不能为空")
    private Long dataId;

    @Schema(description = "回复其他评论的id", example = "8455")
    private Integer replyId;

    @Schema(description = "评论内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "评论内容不能为空")
    private String content;

    @Schema(description = "评论图片地址数组")
    private String picUrls;

    @Schema(description = "归属网站id", example = "24571")
    private Long webId;

}