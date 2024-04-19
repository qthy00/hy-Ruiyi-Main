package cn.iocoder.yudao.module.cms.controller.admin.config.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.util.*;
import com.alibaba.excel.annotation.*;
import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.framework.excel.core.convert.DictConvert;
/**
 * @author Lilia
 * @Description
 * @date 2024/4/19 23:27
 **/
@Schema(description = "管理后台 - 数据表管理 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsDataTableRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "25654")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "模型id", requiredMode = Schema.RequiredMode.REQUIRED, example = "12231")
    @ExcelProperty("模型id")
    private Long modId;

    @Schema(description = "数据表名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @ExcelProperty("数据表名")
    private String tableName;

    @Schema(description = "数据表标识", requiredMode = Schema.RequiredMode.REQUIRED, example = "李四")
    @ExcelProperty("数据表标识")
    private String name;

    @Schema(description = "是否为默认表", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty(value = "是否为默认表", converter = DictConvert.class)
    @DictFormat("infra_boolean_string") // TODO 代码优化：建议设置到对应的 DictTypeConstants 枚举类中
    private Boolean isDefault;

    @Schema(description = "描述", example = "你说的对")
    @ExcelProperty("描述")
    private String description;

}