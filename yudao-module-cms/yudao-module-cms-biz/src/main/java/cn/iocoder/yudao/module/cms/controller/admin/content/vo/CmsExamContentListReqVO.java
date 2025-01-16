package cn.iocoder.yudao.module.cms.controller.admin.content.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * @author Lilia
 * @Description
 * @date 2025/1/13 23:59
 **/
@Schema(description = "CMS-题库列表响应VO")
@Data
@ToString(callSuper = true)
public class CmsExamContentListReqVO {

    @Schema(description = "索引id")
    private Long id;

    @Schema(description = "类型")
    private Integer pattern;

    @Schema(description = "题目类型")
    @ExcelProperty("题目类型")
    private Integer questionType;

    @Schema(description = "题面内容")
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


}
