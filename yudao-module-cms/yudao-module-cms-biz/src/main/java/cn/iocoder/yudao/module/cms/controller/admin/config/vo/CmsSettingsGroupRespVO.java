package cn.iocoder.yudao.module.cms.controller.admin.config.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024-05-19 4:42
 **/
@Schema(description = "管理后台 - 组合数据 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsSettingsGroupRespVO {

    @Schema(description = "组合数据ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "23946")
    @ExcelProperty("组合数据ID")
    private Long id;

    @Schema(description = "分类id", requiredMode = Schema.RequiredMode.REQUIRED, example = "26412")
    @ExcelProperty("分类id")
    private Long cateId;

    @Schema(description = "数据组名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "赵六")
    @ExcelProperty("数据组名称")
    private String name;

    @Schema(description = "数据提示", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("数据提示")
    private String info;

    @Schema(description = "数据字段", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @ExcelProperty("数据字段")
    private String configName;

    @Schema(description = "数据组字段以及类型")
    @ExcelProperty("数据组字段以及类型")
    private List<TypeListItem> typeList;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Data
    public static class TypeListItem {
        @JsonProperty("name")
        private String name;
        @JsonProperty("title")
        private String title;
        @JsonProperty("type")
        private String type;
        @JsonProperty("param")
        private String param;
    }

}