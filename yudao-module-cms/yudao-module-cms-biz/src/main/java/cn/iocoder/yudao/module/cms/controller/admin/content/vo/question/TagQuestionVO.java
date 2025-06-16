package cn.iocoder.yudao.module.cms.controller.admin.content.vo.question;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.TagBaseVO;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Schema(description = "管理后台 - 题目 - 正常信息 Response VO")
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TagQuestionVO extends TagBaseVO {

    @Schema(description = "题目ID")
    private Long id;

    @Schema(description = "所属内容ID")
    private Long contentId;

    @Schema(description = "所属栏目")
    private List<String> categoryNames;

    @Schema(description = "所属站点ID")
    private Long siteId;

    @Schema(description = "题目类型")
    private String type;

    @Schema(description = "来源类型")
    private String sourceType;

    @Schema(description = "试题难度")
    private Integer difficulty;

    @Schema(description = "题面内容")
    private String content;

    @Schema(description = "题面选项")
    private Map<String, String> options;

    @Schema(description = "正确答案")
    private String answer;

    @Schema(description = "答案解析")
    private String analysis;

    @Schema(description = "题目考点")
    private String point;

    @Schema(description = "全栈答题次数")
    private Long num;

    @Schema(description = "正确次数")
    private Long correctNum;

    @Schema(description = "父题目")
    private String parentQuestion;

    @Schema(description = "题目年份")
    private Integer year;

    @Schema(description = "子题目列表")
    private List<TagChildVO> children;

    @Schema(description = "所属栏目信息")
    private List<CmsClassificationsReqVO> classifications;

    @Data
    public static class TagChildVO {
        private Long id;
        private Integer order;
        private String type;
        private String content;
        private Map<String, String> options;
        private String answer;
        private String analysis;
    }
}