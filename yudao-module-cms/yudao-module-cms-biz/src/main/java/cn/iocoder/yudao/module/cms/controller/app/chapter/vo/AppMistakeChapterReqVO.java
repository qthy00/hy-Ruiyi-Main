package cn.iocoder.yudao.module.cms.controller.app.chapter.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2024-09-16 1:21
 **/
@Schema(description = "APP - 用户错题集目录请求 Request VO")
@Data
public class AppMistakeChapterReqVO {

    @Schema(description = "用户唯一id", requiredMode = Schema.RequiredMode.REQUIRED, example = "21169")
    @NotEmpty(message = "用户id不能为空")
    private String uid;

    @Schema(description = "类目编号")
    private Long categoryId;

    @Schema(description = "科目编号")
    @NotEmpty(message = "科目不能为空")
    private Long subjectId;

}
