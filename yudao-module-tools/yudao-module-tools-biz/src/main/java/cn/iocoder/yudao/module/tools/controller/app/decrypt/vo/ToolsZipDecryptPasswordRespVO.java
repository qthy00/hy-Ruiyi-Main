package cn.iocoder.yudao.module.tools.controller.app.decrypt.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - zip压缩包 - 密码列表 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ToolsZipDecryptPasswordRespVO {

    @Schema(description = "索引id", requiredMode = Schema.RequiredMode.REQUIRED, example = "19172")
    @ExcelProperty("索引id")
    private Long id;

    @Schema(description = "压缩包的解压密码", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("压缩包的解压密码")
    private String password;

    @Schema(description = "标记密码无效的用户数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("标记密码无效的用户数量")
    private Integer invalidCount;

    @Schema(description = "标记密码正确的用户数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("标记密码正确的用户数量")
    private Integer validCount;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("状态")
    private Integer status;

    @Schema(description = "提交者", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("提交者")
    private String submitBy;

}
