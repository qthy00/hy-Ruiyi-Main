package cn.iocoder.yudao.module.cms.controller.admin.content.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/1/22 03:54
 **/
@Schema(description = "管理后台 - 题库审核表审核 Request VO")
@Data
public class CmsQuestionSaveReqVO {
    @Schema(description = "所属表名")
    private String tableName;

    @Schema(description = "索引id")
    private Long id;

    @Schema(description = "索引id数组")
    private List<Long> ids;

    @Schema(description = "站点id")
    private Long siteId;

    @Schema(description = "类型[0单项,1多选,2判断,4填空,5案例]")
    private Integer pattern;

    @Schema(description = "题目类型[0采集题,1历年真题,2AI出题,3用户上传]")
    private Integer questionType;

    @Schema(description = "题面内容")
    private String content;

    @Schema(description = "题目选项")
    private String optionBox;

    @Schema(description = "答案")
    private String answer;

    @Schema(description = "解析")
    private String analysis;

    @Schema(description = "考点")
    private String point;

    @Schema(description = "关联标签和栏目")
    private List<CmsClassificationsReqVO> classifications;

    @Schema(description = "通用题干")
    private String parentQuestion;

    @Schema(description = "子题目列表")
    private List<SubQuestion> questionList;

    @Schema(description = "题目难度")
    private Integer difficulty;

    @Schema(description = "题目年份")
    private Integer questionYear;

    @Schema(description = "父级ID")
    private Long parentId;

    @Schema(description = "子题目类型[0单项,1多选,2判断,4填空,5案例]")
    private Integer parentSonPattern;

    @Schema(description = "父级题目下的子题目排序")
    private Integer parentSonOrder;

    @Data
    public static class SubQuestion{

        @Schema(description = "子题目索引id")
        private Long id;

        @Schema(description = "子题目题面内容")
        private String content;

        @Schema(description = "子题目答案")
        private String answer;

        @Schema(description = "子题目选项")
        private String optionBox;

        @Schema(description = "子题目考点")
        private String point;

        @Schema(description = "子题目解析")
        private String analysis;

        @Schema(description = "子题目类型[0单项,1多选,2判断,4填空,5案例]")
        private Integer parentSonPattern;

        @Schema(description = "父级题目下的子题目排序")
        private Integer parentSonOrder;

    }

}
