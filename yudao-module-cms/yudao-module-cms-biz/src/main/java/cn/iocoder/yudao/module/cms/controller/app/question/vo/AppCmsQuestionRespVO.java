package cn.iocoder.yudao.module.cms.controller.app.question.vo;

import cn.iocoder.yudao.module.cms.controller.app.section.vo.AppCmsSectionRespVO;
import cn.iocoder.yudao.module.cms.enums.CmsQuestionPatternEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description 考点练习响应VO
 * @date 2024-09-10 11:19
 **/
@Data
@Schema(description = "用户 APP - CMS考点练习 Response VO")
public class AppCmsQuestionRespVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "题目")
    private String content;

    @Schema(description = "题目类型")
    private Integer pattern;

    @Schema(description = "选项")
    private String optionBox;

    @Schema(description = "答案")
    private String answer;

    @Schema(description = "是否已作答")
    private Boolean isAnswer;

    @Schema(description = "记录已选答案")
    private String record;

    @Schema(description = "解析")
    private String analysis;

    @Schema(description = "考点")
    private String point;

    @Schema(description = "是否显示答案")
    private Boolean showAnalysis;

    @Schema(description = "是否显示答案")
    private Integer isCorrect;

}
