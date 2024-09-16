package cn.iocoder.yudao.module.cms.controller.app.section.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2024-07-07 21:27
 **/
@Data
@Schema(description = "用户 APP - CMS小节 Response VO")
public class AppCmsSectionRespVO {
    @Schema(description = "小节编号")
    private Long id;

    @Schema(description = "小节名称")
    private String name;

    @Schema(description = "章节编号")
    private Long chapterId;

    @Schema(description = "章节名称")
    private String chapterName;

    @Schema(description = "该小节下的题目总量")
    private Long total;
}
