package cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked.vo;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsExamContentRespVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import com.alibaba.excel.annotation.*;
import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.framework.excel.core.convert.DictConvert;
/**
 * @author Lilia
 * @Description
 * @date 2024/5/2 13:49
 **/
@Schema(description = "管理后台 - 试题-待确认答案表（采集数据） Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsExamQuestionUncheckedRespVO {

    @Schema(description = "索引id", requiredMode = Schema.RequiredMode.REQUIRED, example = "19220")
    @ExcelProperty("索引id")
    private Long id;

    @Schema(description = "列表栏目(大类目)")
    @ExcelProperty("列表栏目(大类目)")
    private String catalog;

    @Schema(description = "题目类目")
    @ExcelProperty("题目类目")
    private String category;

    @Schema(description = "题目试卷出处")
    @ExcelProperty("题目试卷出处")
    private String origin;

    @Schema(description = "题目类型")
    @ExcelProperty("题目类型")
    private String type;

    @Schema(description = "原数据发布时间")
    @ExcelProperty("原数据发布时间")
    private LocalDateTime pubTime;

    @Schema(description = "采集来源")
    @ExcelProperty("采集来源")
    private String source;

    @Schema(description = "题目内容")
    @ExcelProperty("题目内容")
    private String content;

    @Schema(description = "题目选项[###进行分割]")
    @ExcelProperty("题目选项")
    private String optionBox;

    @Schema(description = "采集时的答案")
    @ExcelProperty("采集时的答案")
    private String answerAcq;

    @Schema(description = "采集时的答案")
    @ExcelProperty("采集时的答案")
    private String answerAnaly;

    @Schema(description = "采集时的答案")
    @ExcelProperty("采集时的答案")
    private String answerPoint;

    @Schema(description = "参考答案图示")
    @ExcelProperty("参考答案图示")
    private String answerPic;

    @Schema(description = "原采集搜索关键字")
    @ExcelProperty("原采集搜索关键字")
    private String keyword;

    @Schema(description = "采集地址")
    @ExcelProperty("采集地址")
    private String acqAddress;

    @Schema(description = "是否已被确认答案,默认0待确认")
    @ExcelProperty(value = "是否已被确认答案,默认0待确认", converter = DictConvert.class)
    @DictFormat("infra_boolean_string") // TODO 代码优化：建议设置到对应的 DictTypeConstants 枚举类中
    private Boolean isChecked;

    @Schema(description = "最终答案[只填写选项即可],简答题例外")
    @ExcelProperty("最终答案[只填写选项即可],简答题例外")
    private String answer;

    @Schema(description = "类型")
    @ExcelProperty("类型")
    private Integer pattern;

    @Schema(description = "是否合而为一")
    @ExcelProperty("是否合而为一")
    private Boolean allToOne;

    @Schema(description = "父级ID")
    @ExcelProperty("父级ID")
    private Long parentId;

    @Schema(description = "通用题干")
    @ExcelProperty("通用题干")
    private String parentQuestion;

    @Schema(description = "子题目类型[0单项,1多选,2判断,4填空,5案例]")
    @ExcelProperty("子题目类型")
    private String parentSonPattern;

    @Schema(description = "父级题目下的子题目排序")
    @ExcelProperty("子题目排序")
    private Integer parentSonOrder;

    @Schema(description = "题目难度")
    @ExcelProperty("题目难度")
    private Integer difficulty;

    @Schema(description = "题目年份")
    @ExcelProperty("题目年份")
    private Integer questionYear;

    @Schema(description = "栏目科目信息")
    @ExcelProperty("栏目科目信息")
    private List<CmsExamQuestionUncheckedRespVO> questionList;

}