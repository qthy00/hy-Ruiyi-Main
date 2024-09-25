package cn.iocoder.yudao.module.cms.controller.admin.config.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2024/4/21 10:24
 **/
@Schema(description = "CMS - 数据表精简列表 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsDataTableSimpleRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "25654")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "数据表名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @ExcelProperty("数据表名")
    private String tableName;

    @Schema(description = "数据表标识", requiredMode = Schema.RequiredMode.REQUIRED, example = "李四")
    @ExcelProperty("数据表标识")
    private String name;
}
