package cn.iocoder.yudao.module.cms.controller.admin.content.vo;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import cn.iocoder.yudao.module.cms.dal.dto.ContentDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.util.List;
import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/1/22 03:54
 **/
@Schema(description = "管理后台 - 题库审核表审核 Request VO")
@Data
public class CmsQuestionSaveReqVO extends ContentDTO {
    @Schema(description = "所属表名")
    private String tableName;

    @Schema(description = "索引id")
    private Long id;

    @Schema(description = "索引id数组")
    private List<Long> ids;

    @Schema(description = "站点id")
    private Long siteId;

    @Schema(description = "类型[0单项,1多选,2判断,4填空,5案例]")
    private Integer type;

    @Schema(description = "题目类型[0采集题,1历年真题,2AI出题,3用户上传]")
    private Integer sourceType;

    @Schema(description = "题面内容")
    private String content;

    @Schema(description = "题目选项")
    private Map<String, String> options;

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
    private Integer parentSonType;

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
        private List<Map<String, String>> options;

        @Schema(description = "子题目考点")
        private String point;

        @Schema(description = "子题目解析")
        private String analysis;

        @Schema(description = "子题目类型[0单项,1多选,2判断,4填空,5案例]")
        private Integer parentSonType;

        @Schema(description = "父级题目下的子题目排序")
        private Integer parentSonOrder;

    }

    public static CmsQuestionSaveReqVO newInstance(CmsContentDO content, CmsQuestionDO question, boolean preview) {
        CmsQuestionSaveReqVO dto = new CmsQuestionSaveReqVO();
        dto.initByContent(content, preview);
        BeanUtils.copyProperties(question, dto);
        return dto;
    }

}
