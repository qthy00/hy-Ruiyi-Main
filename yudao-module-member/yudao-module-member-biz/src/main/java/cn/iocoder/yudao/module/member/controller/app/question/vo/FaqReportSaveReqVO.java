package cn.iocoder.yudao.module.member.controller.app.question.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 用户问题反馈新增 Request VO")
@Data
public class FaqReportSaveReqVO {

    @Schema(description = "问题标题")
    private String question;

    @Schema(description = "补充说明", requiredMode = Schema.RequiredMode.REQUIRED, example = "随便")
    private String description;

    @Schema(description = "附件")
    private List<String> attachments;


}