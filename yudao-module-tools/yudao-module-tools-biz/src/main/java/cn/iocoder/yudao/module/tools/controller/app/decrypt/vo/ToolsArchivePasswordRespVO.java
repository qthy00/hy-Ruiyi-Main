package cn.iocoder.yudao.module.tools.controller.app.decrypt.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - zip压缩包 - 密码列表 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ToolsArchivePasswordRespVO {


    @Schema(description = "是否有权限", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否有权限")
    private Boolean hasAccess;

    @Schema(description = "密码列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("密码列表")
    private List<ToolsZipDecryptPasswordRespVO> passwords;


}
