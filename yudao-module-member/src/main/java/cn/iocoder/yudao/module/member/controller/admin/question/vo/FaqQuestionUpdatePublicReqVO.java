package cn.iocoder.yudao.module.member.controller.admin.question.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 用户问题反馈新增 Request VO")
@Data
public class FaqQuestionUpdatePublicReqVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "22023")
    private Long id;

    @Schema(description = "是否公开到FAQ")
    private Boolean isPublic;


}