package cn.iocoder.yudao.module.cms.controller.admin.section.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import jakarta.validation.constraints.*;
/**
 * @author Lilia
 * @Description
 * @date 2024-06-29 0:43
 **/
@Schema(description = "管理后台 - 章节下的小节新增/修改 Request VO")
@Data
public class CmsSectionSaveReqVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "18103")
    private Long id;

    @Schema(description = "小节名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    private String name;

    @Schema(description = "所属章节ID", example = "14011")
    private Long chapterId;

    @Schema(description = "所属站点ID", example = "32315")
    private Long siteId;

    @Schema(description = "排序", example = "32315")
    private Integer myOrder;

}