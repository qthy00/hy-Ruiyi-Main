package cn.iocoder.yudao.module.cms.controller.app.chapter.vo;

import cn.iocoder.yudao.module.cms.controller.app.section.vo.AppCmsSectionRespVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description CMS章节响应VO
 * @date 2024-06-16 15:30
 **/
@Data
@Schema(description = "用户 APP - CMS章节 Response VO")
public class AppCmsChapterRespVO {
    @Schema(description = "分类编号")
    private Long id;

    @Schema(description = "分类名称")
    private String name;

    @Schema(description = "总计")
    private Long total;

    @Schema(description = "小节列表")
    private List<AppCmsSectionRespVO> sectionList;

    @Schema(description = "已完成数量")
    private Integer completedCount;

    @Schema(description = "正确率")
    private Double accuracyRate;

}
