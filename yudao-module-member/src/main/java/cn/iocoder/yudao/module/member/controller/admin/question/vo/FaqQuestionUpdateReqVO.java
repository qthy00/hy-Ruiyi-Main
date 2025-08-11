package cn.iocoder.yudao.module.member.controller.admin.question.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 用户问题反馈新增 Request VO")
@Data
public class FaqQuestionUpdateReqVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "22023")
    private Long id;

    @Schema(description = "回复人")
    private String repliedBy;

    @Schema(description = "问题分类")
    private Integer category;

    @Schema(description = "回复内容")
    private String reply;

    @Schema(description = "是否公开到FAQ")
    private Boolean isPublic;


}