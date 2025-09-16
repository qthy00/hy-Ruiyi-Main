package cn.iocoder.yudao.module.cms.controller.app.exam.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

/**
 * @author Lilia
 * @Description
 * @date 2024-09-10 6:11
 **/
@Schema(description = "APP - 考点练习 Request VO")
@Data
@ToString(callSuper = true)
public class AppCmsQuestionReqVO {

    @Schema(description = "用户唯一ID", example = "29518")
    private Long uid;

    @Schema(description = "所属栏目ID", example = "29518")
    private Long categoryId;

    @Schema(description = "所属科目ID", example = "29518")
    private Long subjectId;

    @Schema(description = "所属章节ID", example = "29518")
    private Long chapterId;

    @Schema(description = "所属小节ID", example = "29518")
    private Long sectionId;

    @Schema(description = "题目类型")
    private Integer type;

    @Schema(description = "作答状态")
    private Integer status;

    @Schema(description = "题量")
    private Integer amount = 1000;

    @Schema(description = "是否随机")
    private Boolean random = true;
}
