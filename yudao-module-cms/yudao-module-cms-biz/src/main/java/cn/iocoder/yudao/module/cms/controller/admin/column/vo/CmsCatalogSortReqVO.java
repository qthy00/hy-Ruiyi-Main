package cn.iocoder.yudao.module.cms.controller.admin.column.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/3 20:37
 **/
@Schema(description = "CMS- 栏目操作 Request VO")
@Data
public class CmsCatalogSortReqVO {

    @Schema(description = "排序栏目ID")
    @NotNull
    private Long id;

    @Schema(description = "顺序变化值（正数向上移动，负数向下移动）")
    private Integer sort;

    @Schema(description = "栏目是否可见")
    public Boolean visible;

    @Schema(description = "合并栏目ID")
    public List<Long> mergeIds;
}
