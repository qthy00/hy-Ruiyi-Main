package cn.iocoder.yudao.module.cms.controller.admin.content.vo;

import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.framework.excel.core.convert.DictConvert;
import cn.iocoder.yudao.module.cms.controller.admin.columnManager.vo.CmsColumnInfoTagRespVO;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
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

    @Schema(description = "关联章节")
    @ExcelProperty("关联章节")
    private String chapter;

    @Schema(description = "题目出处")
    @ExcelProperty("题目出处")
    private String origin;

    @Schema(description = "答题次数")
    @ExcelProperty("答题次数")
    private Long num;

    @Schema(description = "答题正确次数")
    @ExcelProperty("答题正确次数")
    private Long correctNum;

    @Schema(description = "栏目标签")
    @ExcelProperty("栏目标签")
    private List<CmsColumnInfoTagRespVO> tags;

}