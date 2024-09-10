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
    @Schema(description = "分类编号")
    private Long id;

    @Schema(description = "分类名称")
    private String name;

    private Long chapterId;

    @Schema(description = "总计")
    private Long total;
}
