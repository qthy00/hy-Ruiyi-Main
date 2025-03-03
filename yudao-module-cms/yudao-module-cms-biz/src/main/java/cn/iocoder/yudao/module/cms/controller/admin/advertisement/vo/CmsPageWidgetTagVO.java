package cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/2 20:37
 **/
@Schema(description = "管理后台 - 栏目标签数据对象 Response VO")
@Data
public class CmsPageWidgetTagVO {
    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "23878")
    private Long id;

    @Schema(description = "所属站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "23878")
    private Long siteId;

    @Schema(description = "所属栏目ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "21196")
    private Long catalogId;

    @Schema(description = "所属栏目祖级IDs", requiredMode = Schema.RequiredMode.REQUIRED, example = "21196")
    private String catalogAncestors;

    @Schema(description = "类型ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private String type;

    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    private String name;

    @Schema(description = "编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    @Schema(description = "发布通道编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String publishPipeCode;

    @Schema(description = "页面部件扩展数据")
    private Object contentObj;

}

