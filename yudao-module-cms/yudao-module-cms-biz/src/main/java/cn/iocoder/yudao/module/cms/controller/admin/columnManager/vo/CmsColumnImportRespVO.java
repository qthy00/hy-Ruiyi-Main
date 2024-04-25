package cn.iocoder.yudao.module.cms.controller.admin.columnManager.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.Dictionary;
import java.util.List;
import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2024/4/24 11:37
 **/

@Schema(description = "CMS - 栏目导入 Response VO")
@Data
@Builder
public class CmsColumnImportRespVO {
    @Schema(description = "创建成功的栏目名数组", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> createColumnNames;

    @Schema(description = "更新成功的栏目名数组", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> updateColumnNames;

    @Schema(description = "导入失败的栏目集合，key 为栏目名，value 为失败原因", requiredMode = Schema.RequiredMode.REQUIRED)
    private Map<String, String> failureColumnNames;
}
