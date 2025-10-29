package cn.iocoder.yudao.module.cms.controller.app.content.qBank.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * @author Lilia
 * @Description
 * @date 2024-09-10 6:11
 **/
@Schema(description = "APP - 考点练习 Request VO")
@Data
@ToString(callSuper = true)
public class AppCmsQuestionReqVO extends PageParam {

    @Schema(description = "用户唯一ID", example = "29518")
    private Long uid;

    @Schema(description = "所属栏目ID", example = "29518")
    private Long categoryId;

    @Schema(description = "所属科目ID", example = "29518")
    private Long subjectId;

    @Schema(description = "所属章节ID", example = "29518")
    private Long chapterId;

    @Schema(description = "所属小节ID", example = "29518")
    private Long sectionId;

    @Schema(description = "题目类型")
    private Integer type;

    @Schema(description = "作答状态")
    private Integer status;

    @Schema(description = "是否随机")
    private Boolean random = true;

    @Schema(description = "是否掌握")
    private Boolean mastery;

    @Schema(description = "时间范围")
    private LocalDateTime[] times;
}
