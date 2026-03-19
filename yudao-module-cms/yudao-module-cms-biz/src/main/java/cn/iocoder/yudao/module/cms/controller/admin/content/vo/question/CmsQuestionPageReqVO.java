package cn.iocoder.yudao.module.cms.controller.admin.content.vo.question;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024/4/19 9:05
 **/
@Schema(description = "管理后台 - 软件类资讯表 - 正常信息分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsQuestionPageReqVO extends PageParam {


    @Schema(description = "内容ID")
    private List<Long> contentIds;

    @Schema(description = "栏站点id")
    private Long siteId;

    @Schema(description = "栏目id")
    private Long categoryId;

    @Schema(description = "科目id")
    private Long subjectId;

    @Schema(description = "所属章节")
    private Long chapterId;

    @Schema(description = "所属小节")
    private Long sectionId;

    @Schema(description = "是否已分配科目")
    private Integer subjected;

    @Schema(description = "题目类型")
    private Integer type;

    @Schema(description = "题目")
    private String content;

    @Schema(description = "创作类型")
    private Integer sourceType;

    @Schema(description = "题目选项")
    private String options;

    @Schema(description = "答案")
    private String answer;

    @Schema(description = "解析")
    private String analysis;

    @Schema(description = "考点")
    private String point;



}