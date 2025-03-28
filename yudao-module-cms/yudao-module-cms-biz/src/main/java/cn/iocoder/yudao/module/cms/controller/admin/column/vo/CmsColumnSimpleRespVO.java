package cn.iocoder.yudao.module.cms.controller.admin.column.vo;

import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.module.cms.enums.DictTypeConstants;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author Lilia
 * @Description
 * @date 2024/4/18 16:31
 **/
@Schema(description = "CMS - 栏目精简信息 Response VO")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CmsColumnSimpleRespVO {
    @Schema(description = "栏目id", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("栏目id")
    private Long id;

    @Schema(description = "父栏目id", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("父栏目id")
    private Long parentId;

    @Schema(description = "栏目名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("栏目名称")
    private String name;

    @Schema(description = "所属数据表", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("所属数据表")
    private String tableName;

    @Schema(description = "是否为终极栏目", requiredMode = Schema.RequiredMode.REQUIRED)
    @DictFormat(DictTypeConstants.BOOLEAN_STRING)
    private Boolean isLast;

    @Schema(description = "是否禁用", requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean disabled = false;

    @Schema(description = "栏目类型")
    private String catalogType;

    @Schema(description = "内部链接")
    private String internalUrl;
}
