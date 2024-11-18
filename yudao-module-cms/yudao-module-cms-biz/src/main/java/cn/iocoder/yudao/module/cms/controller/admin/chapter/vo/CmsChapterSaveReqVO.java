package cn.iocoder.yudao.module.cms.controller.admin.chapter.vo;

import cn.iocoder.yudao.module.cms.controller.admin.section.vo.CmsSectionSaveReqVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import jakarta.validation.constraints.*;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024-06-29 0:17
 **/
@Schema(description = "管理后台 - 章节新增/修改 Request VO")
@Data
public class CmsChapterSaveReqVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "20659")
    private Long id;

    @Schema(description = "章节名", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @NotEmpty(message = "章节名不能为空")
    private String name;

    @Schema(description = "所属科目ID", example = "17985")
    private Long subjectId;

    @Schema(description = "所属站点ID", example = "26507")
    private Long siteId;

    private Integer myOrder;

    private List<CmsSectionSaveReqVO> sections;

}