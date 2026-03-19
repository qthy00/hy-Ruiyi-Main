package cn.iocoder.yudao.module.tools.controller.app.decrypt.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Schema(description = "管理后台 - zip压缩包 - md5记录新增/修改 Request VO")
@Data
public class ToolsZipDecryptSaveReqVO {

    @Schema(description = "MD5值", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "压缩包的MD5值不能为空")
    private String md5Hash;

    @Schema(description = "压缩包的密码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "压缩包的密码不能为空")
    private String password;

    @Schema(description = "备注", requiredMode = Schema.RequiredMode.REQUIRED)
    private String remark;

}