package cn.iocoder.yudao.module.cms.controller.admin.column.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/3 20:37
 **/
@Schema(description = "CMS- 栏目排序 Request VO")
@Data
public class CmsCatalogSortReqVO {

    @Schema(description = "排序栏目ID")
    @NotNull
    private Long id;

    @Schema(description = "顺序变化值（正数向上移动，负数向下移动）")
    @NotNull
    private Integer sort;
}
