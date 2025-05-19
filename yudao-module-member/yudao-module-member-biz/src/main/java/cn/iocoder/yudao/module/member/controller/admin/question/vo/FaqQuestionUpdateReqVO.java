package cn.iocoder.yudao.module.member.controller.admin.question.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 用户问题反馈新增 Request VO")
@Data
public class FaqQuestionUpdateReqVO {

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "2868")
    private Long siteId;

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "2868")
    private Long userId;

    @Schema(description = "用户姓名", requiredMode = Schema.RequiredMode.REQUIRED, example = "2868")
    @NotNull(message = "用户ID不能为空")
    private String userName;

    @Schema(description = "用户邮箱", requiredMode = Schema.RequiredMode.REQUIRED, example = "2868")
    @NotNull(message = "用户邮箱不能为空")
    @Email(message = "用户邮箱格式不正确")
    private String email;

    @Schema(description = "问题标题")
    private String question;

    @Schema(description = "问题分类", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer category;

    @Schema(description = "补充说明", requiredMode = Schema.RequiredMode.REQUIRED, example = "随便")
    private String description;

    @Schema(description = "附件")
    private List<String> attachments;


}