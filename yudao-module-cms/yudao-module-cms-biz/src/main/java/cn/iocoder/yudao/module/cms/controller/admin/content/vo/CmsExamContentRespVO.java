package cn.iocoder.yudao.module.cms.controller.admin.content.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024/5/3 18:48
 **/
@Schema(description = "CMS - 题库信息 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsExamContentRespVO {

    @Schema(description = "索引id")
    @ExcelProperty("索引id")
    private Long id;

    @Schema(description = "归属站点id")
    @ExcelProperty("归属站点id")
    private Long siteId;

    @Schema(description = "类型")
    @ExcelProperty("类型")
    private Integer pattern;

    @Schema(description = "题目类型")
    @ExcelProperty("题目类型")
    private Integer questionType;

    @Schema(description = "试题难度")
    @ExcelProperty("试题难度")
    private Integer difficulty;

    @Schema(description = "题面内容")
    @ExcelProperty("题面内容")
    private String content;

    @Schema(description = "题目选项")
    @ExcelProperty("题目选项")
    private String optionBox;

    @Schema(description = "答案")
    @ExcelProperty("答案")
    private String answer;

    @Schema(description = "解析")
    @ExcelProperty("解析")
    private String analysis;

    @Schema(description = "考点")
    @ExcelProperty("考点")
    private String point;

    @Schema(description = "答题次数")
    @ExcelProperty("答题次数")
    private Long num;

    @Schema(description = "答题正确次数")
    @ExcelProperty("答题正确次数")
    private Long correctNum;

    @Schema(description = "栏目科目信息")
    @ExcelProperty("栏目科目信息")
    private List<CmsClassificationsRespVO> classifications;

    @Schema(description = "通用题干")
    @ExcelProperty("通用题干")
    private String parentQuestion;

    @Schema(description = "子题目类型[0单项,1多选,2判断,4填空,5案例]")
    @ExcelProperty("子题目类型")
    private Integer parentSonPattern;

    @Schema(description = "父级题目下的子题目排序")
    @ExcelProperty("子题目排序")
    private Integer parentSonOrder;

    @Schema(description = "题目年份")
    @ExcelProperty("题目年份")
    private Integer questionYear;

    @Schema(description = "栏目科目信息")
    @ExcelProperty("栏目科目信息")
    private List<CmsExamContentRespVO> questionList;


}