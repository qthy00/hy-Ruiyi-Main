package cn.iocoder.yudao.module.cms.controller.admin.subject.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024-05-31 17:03
 **/
@Schema(description = "管理后台 - 考试信息 Request VO")
@Data
@ToString(callSuper = true)
public class TagExamInfoVO {

    @Schema(description = "科目ID")
    private Long id;

    @Schema(description = "考试分类")
    private String category;

    @Schema(description = "考试名称")
    private String name;

    @Schema(description = "考试科目")
    private String subject;

    @Schema(description = "考试时间")
    private String examTime;

    @Schema(description = "查分时间")
    private String scoreTime;

    @Schema(description = "注册时间")
    private String[] registerTime;

    @Schema(description = "考试信息")
    private List<Property> questionInfo;

    @Schema(description = "分值条件")
    private CmsSubjectWithChapterVO.Condition condition;

    @Data
    public static class Property {
        private String type;
        private Integer count;
        private BigDecimal score;
    }

}