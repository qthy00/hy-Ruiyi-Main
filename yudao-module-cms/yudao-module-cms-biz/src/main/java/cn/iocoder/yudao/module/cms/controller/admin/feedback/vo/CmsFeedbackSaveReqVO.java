package cn.iocoder.yudao.module.cms.controller.admin.feedback.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 用户反馈新增/修改 Request VO")
@Data
public class CmsFeedbackSaveReqVO {

    @Schema(description = "索引id", requiredMode = Schema.RequiredMode.REQUIRED, example = "17485")
    private Long id;

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "16309")
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @Schema(description = "用户昵称", example = "赵六")
    private String userNickname;

    @Schema(description = "用户头像")
    private String userAvatar;

    @Schema(description = "是否匿名", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否匿名不能为空")
    private Boolean anonymous;

    @Schema(description = "错误类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "错误类型不能为空")
    private Integer type;

    @Schema(description = "关联信息ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "16360")
    @NotNull(message = "关联信息ID不能为空")
    private Long dataId;

    @Schema(description = "反馈内容")
    private String text;

    @Schema(description = "反馈回复")
    private String reply;

    @Schema(description = "站点ID", example = "1076")
    private Long webId;

}