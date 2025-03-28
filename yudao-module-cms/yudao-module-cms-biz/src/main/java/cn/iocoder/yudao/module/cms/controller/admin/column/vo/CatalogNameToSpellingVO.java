package cn.iocoder.yudao.module.cms.controller.admin.column.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.apache.poi.ss.formula.functions.T;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/3 18:51
 **/
@Schema(description = "CMS-栏目更新状态 Request VO")
@Data
public class CatalogNameToSpellingVO {

    @Schema(description = "父栏目ID")
    private Long parentId;

    @Schema(description = "栏目名称")
    @NotEmpty
    @NotNull
    private String name;
}
