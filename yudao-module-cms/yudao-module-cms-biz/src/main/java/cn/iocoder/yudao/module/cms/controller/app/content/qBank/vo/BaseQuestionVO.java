package cn.iocoder.yudao.module.cms.controller.app.content.qBank.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/10/29 14:57
 **/
@Data
@Schema(description = "用户 APP - 题目基本信息 Response VO")
public class BaseQuestionVO {

        @Schema(description = "编号")
        private Long id;

        @Schema(description = "题目信息ID")
        private Long contentId;

        @Schema(description = "题目")
        private String content;

        @Schema(description = "题目类型")
        private Integer type;

        @Schema(description = "选项")
        private Map<String, String> options;

        @Schema(description = "父级ID")
        private Long parentId;

        @Schema(description = "子题题目类型")
        private Integer parentSonType;

        @Schema(description = "子题顺序")
        private Integer parentSonOrder;

        @Schema(description = "父题目 通用题干")
        private String parentQuestion;

        @Schema(description = "答案")
        private String answer;

        @Schema(description = "解析")
        private String analysis;

        @Schema(description = "考点")
        private String point;

        @Schema(description = "试题难度")
        private Integer difficulty;

        @Schema(description = "题目年份")
        private Integer year;


}
