package cn.iocoder.yudao.module.cms.controller.app.content.qBank.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

/**
 * @author Lilia
 * @Description 考点练习响应VO
 * @date 2024-09-10 11:19
 **/
@Data
@Schema(description = "用户 APP - CMS考点练习 Response VO")
public class AppQuestionVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "题目信息ID")
    private Long contentId;

    @Schema(description = "题目")
    private String content;

    @Schema(description = "题目类型")
    private Integer type;

    @Schema(description = "题目类型")
    private String typeName;

    @Schema(description = "选项")
    private Map<String, String> options;

    @Schema(description = "父级ID")
    private Long parentId;

    @Schema(description = "所辖题目类型")
    private Integer parentSonType;

    @Schema(description = "子题顺序")
    private Integer parentSonOrder;

    @Schema(description = "父题目 通用题干")
    private String parentQuestion;

    @Schema(description = "问题顺序")
    private Integer sort;

    @Schema(description = "分数")
    private BigDecimal score;

}
