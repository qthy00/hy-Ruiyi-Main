package cn.iocoder.yudao.module.cms.controller.admin.publishPipe.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/19 20:33
 **/
@Schema(description = "管理后台 - 发布通道简略 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsSimplePublishPipeRespVO {
    @Schema(description = "发布点名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @ExcelProperty("发布点名称")
    private String name;

    @Schema(description = "发布点编码（同站点唯一标识）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("发布点编码（同站点唯一标识）")
    private String code;
}
