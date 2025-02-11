package cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked.vo;

import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 试题-待确认答案表（采集数据）分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsExamQuestionUncheckedPageReqVO extends PageParam {

    @Schema(description = "列表栏目(大类目)")
    private String catalog;

    @Schema(description = "题目类目")
    private String category;

    //@Schema(description = "题目试卷出处")
    //private String origin;

    @Schema(description = "题目类型")
    private String type;

    @Schema(description = "原数据发布时间")
    private LocalDateTime pubTime;

    @Schema(description = "采集来源")
    private String source;

    @Schema(description = "题目内容")
    private String content;

    @Schema(description = "题目选项[###进行分割]")
    private String optionBox;

    @Schema(description = "采集时的答案")
    private String answerAcq;

    @Schema(description = "采集时答案解析")
    private String answerAnaly;

    @Schema(description = "采集时题目考点")
    private String answerPoint;

    @Schema(description = "参考答案图示")
    private String answerPic;

    @Schema(description = "原采集搜索关键字")
    private String keyword;

    @Schema(description = "采集地址")
    private String acqAddress;

    @Schema(description = "是否已被确认答案,默认0待确认")
    private Boolean isChecked;

    @Schema(description = "最终答案[只填写选项即可],简答题例外")
    private String answer;

    @Schema(description = "父级ID")
    private Long parentId;

}