package cn.iocoder.yudao.module.cms.controller.admin.dynamicPage.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import org.apache.poi.ss.formula.functions.T;

@Schema(description = "管理后台 - 动态页面新增/修改 Request VO")
@Data
@NoArgsConstructor
public class CmsDynamicPageSaveReqVO {

    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "13206")
    private Long id;

    @Schema(description = "站点ID")
    private Long siteId;

    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋艿")
    @NotEmpty(message = "名称不能为空")
    private String name;

    @Schema(description = "编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "编码不能为空")
    private String code;

    @Schema(description = "路径", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "路径不能为空")
    private String path;

    @Schema(description = "初始数据类型", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> initDataTypes;

    @Schema(description = "发布通道模板配置", requiredMode = Schema.RequiredMode.REQUIRED)

    private Map<String, String> templates;

    @Schema(description = "备注", requiredMode = Schema.RequiredMode.REQUIRED, example = "随便")
    private String remark;

}