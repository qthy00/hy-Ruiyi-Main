package cn.iocoder.yudao.module.cms.controller.admin.config.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024/4/20 9:45
 **/
@Schema(description = "CMS - 基于数据库的表结构，导入表和字段定义 Request VO")
@Data
public class CmsDataCreateListReqVO {

    @Schema(description = "站点ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "所属站点ID不能为空，请联系管理员")
    private Long siteId;

    @Schema(description = "数据源配置的编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "数据源配置的编号不能为空")
    private Long dataSourceConfigId;

    @Schema(description = "表名数组", requiredMode = Schema.RequiredMode.REQUIRED, example = "[1, 2, 3]")
    @NotNull(message = "表名数组不能为空")
    private List<String> tableNames;


}
