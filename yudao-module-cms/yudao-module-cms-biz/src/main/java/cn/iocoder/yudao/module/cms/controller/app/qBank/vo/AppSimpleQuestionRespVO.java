package cn.iocoder.yudao.module.cms.controller.app.qBank.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author Lilia
 * @Description 展示题目列表响应VO
 * @date 2026-01-27 11:19
 **/
@Data
@Schema(description = "用户 APP - 展示题目列表 Response VO")
public class AppSimpleQuestionRespVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "题目信息ID")
    private Long contentId;

    @Schema(description = "所属栏目ID")
    private Long categoryId;

    @Schema(description = "所属栏目名称")
    private String categoryName;

    @Schema(description = "题目")
    private String title;

    @Schema(description = "题目类型")
    private Integer type;

    @Schema(description = "题目类型")
    private String typeName;

}
