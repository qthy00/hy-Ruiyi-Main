package cn.iocoder.yudao.module.cms.controller.app.chapter.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author Lilia
 * @Description CMS章节响应VO
 * @date 2024-06-16 15:30
 **/
@Data
@Schema(description = "用户 APP - CMS章节 Response VO")
public class AppCmsChapterSimpleRespVO {
    @Schema(description = "分类编号")
    private Long id;

    @Schema(description = "分类名称")
    private String name;

    @Schema(description = "总计")
    private Long total;

    @Schema(description = "小节数量")
    private Long sectionCount;

    @Schema(description = "已完成数量")
    private Long completedCount;

    @Schema(description = "正确率")
    private Double accuracyRate;

}
