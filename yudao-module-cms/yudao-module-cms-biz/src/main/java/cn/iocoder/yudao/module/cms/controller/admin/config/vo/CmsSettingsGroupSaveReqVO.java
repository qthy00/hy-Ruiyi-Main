package cn.iocoder.yudao.module.cms.controller.admin.config.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024-05-19 4:42
 **/
@Schema(description = "管理后台 - 组合数据新增/修改 Request VO")
@Data
public class CmsSettingsGroupSaveReqVO {

    @Schema(description = "组合数据ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "23946")
    private Long id;

    @Schema(description = "分类id", requiredMode = Schema.RequiredMode.REQUIRED, example = "26412")
    @NotNull(message = "分类id不能为空")
    private Long cateId;

    @Schema(description = "所属站点id", requiredMode = Schema.RequiredMode.REQUIRED, example = "26412")
    private Long siteId;

    @Schema(description = "数据组名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "赵六")
    @NotEmpty(message = "数据组名称不能为空")
    private String name;

    @Schema(description = "数据提示", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "数据提示不能为空")
    private String info;

    @Schema(description = "数据字段", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @NotEmpty(message = "数据字段不能为空")
    private String configName;

    private List<TypeListItem> typeList;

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