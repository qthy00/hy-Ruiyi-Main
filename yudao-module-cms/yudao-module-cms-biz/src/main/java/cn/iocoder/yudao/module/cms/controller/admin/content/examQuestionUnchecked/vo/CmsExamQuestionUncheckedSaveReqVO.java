package cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked.vo;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024/5/2 23:05
 **/
@Schema(description = "管理后台 - 试题-待确认答案表（采集数据）新增/修改 Request VO")
@Data
public class CmsExamQuestionUncheckedSaveReqVO {

    @Schema(description = "索引id", requiredMode = Schema.RequiredMode.REQUIRED, example = "19220")
    private Long id;

    @Schema(description = "是否已被确认答案,默认0待确认")
    private Boolean isChecked;

    @Schema(description = "最终答案[只填写选项即可],简答题例外")
    private String answer;

    @Schema(description = "所属站点id", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long siteId;

    @Schema(description = "所属表名")
    private String tableName;

    //@Schema(description = "题目试卷出处")
    //private String origin;
    //@Schema(description = "章节")
    //private String chapter;
    @Schema(description = "知识点")
    private String point;
    @Schema(description = "解析")
    private String analysis;

    @Schema(description = "解析")
    private Integer questionType;

    private Integer subjected;

    @Schema(description = "关联标签和栏目")
    private List<CmsClassificationsReqVO> classifications;

}