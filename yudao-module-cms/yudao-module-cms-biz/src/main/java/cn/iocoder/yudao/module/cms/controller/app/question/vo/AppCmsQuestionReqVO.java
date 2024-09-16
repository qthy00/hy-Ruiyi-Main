package cn.iocoder.yudao.module.cms.controller.app.question.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;
import org.jetbrains.annotations.NotNull;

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
    @NotNull
    private String uid;

    @Schema(description = "所属栏目ID", example = "29518")
    private Long categoryId;

    @Schema(description = "所属科目ID", example = "29518")
    private Long subjectId;

    @Schema(description = "所属章节ID", example = "29518")
    private Long chapterId;

    @Schema(description = "所属小节ID", example = "29518")
    private Long sectionId;

    @Schema(description = "题目类型")
    private Integer pattern;

    @Schema(description = "作答状态")
    private Integer status;

    @Schema(description = "题量")
    private Integer amount;
}
