package cn.iocoder.yudao.module.cms.controller.app.content.qBank.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

/**
 * @author Lilia
 * @Description
 * @date 2025/10/29 10:33
 **/
@Schema(description = "用户App - 题库 - AI处理 Request VO")
@Data
@ToString(callSuper = true)
public class CmsQuestionAIReqVO {

    @Schema(description = "栏目ID")
    private Long categoryId;

    @Schema(description = "科目ID")
    private Long subjectId;

    @Schema(description = "章节ID")
    private Long chapterId;

    @Schema(description = "题目指定ID类型")
    private String type;

}