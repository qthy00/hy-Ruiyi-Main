package cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked.vo;

import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

@Schema(description = "管理后台 - 试题-待确认答案表（采集数据）分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsExamQuestionUncheckedPageReqVO extends PageParam {

    @Schema(description = "题目")
    private String content;

    @Schema(description = "列表栏目(大类目)")
    private String catalog;

    @Schema(description = "题目类目")
    private String category;

    @Schema(description = "题目类型")
    private String type;

    @Schema(description = "采集来源")
    private String source;

    @Schema(description = "采集时题目考点")
    private String answerPoint;

}