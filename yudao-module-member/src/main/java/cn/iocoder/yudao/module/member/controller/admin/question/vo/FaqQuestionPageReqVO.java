package cn.iocoder.yudao.module.member.controller.admin.question.vo;

import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

@Schema(description = "管理后台 - 用户问题反馈分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class FaqQuestionPageReqVO extends PageParam {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "站点ID")
    private Long siteId;

    @Schema(description = "问题标题")
    private String question;

    @Schema(description = "问题分类")
    private Integer category;

    @Schema(description = "状态", example = "1")
    private Integer status;


}