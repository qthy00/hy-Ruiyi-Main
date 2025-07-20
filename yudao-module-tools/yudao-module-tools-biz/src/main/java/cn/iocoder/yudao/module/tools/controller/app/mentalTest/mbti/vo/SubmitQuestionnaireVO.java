package cn.iocoder.yudao.module.tools.controller.app.mentalTest.mbti.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/15 11:48
 **/
@Data
@Schema(description = "用户APP - 测试问卷提交 Request VO")
public class SubmitQuestionnaireVO {

    @Schema(description = "工具ID")
    @NotNull(message = "工具ID不能为空")
    private Long toolId;

    @Schema(description = "测试会话ID")
    @NotNull(message = "测试会话ID不能为空")
    private Long sessionId;

    @Schema(description = "答案")
    @NotNull(message = "答案不能为空")
    private Map<Integer, String> answers;

    @Schema(description = "测试类型")
    @NotNull(message = "测试类型不能为空")
    private String testType;
}
