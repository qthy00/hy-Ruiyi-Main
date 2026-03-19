package cn.iocoder.yudao.module.cms.controller.admin.customForm.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 自定义表单新增/修改 Request VO")
@Data
public class CmsCustomFormSaveReqVO {

    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "8418")
    private Long id;

    @Schema(description = "站点ID ", requiredMode = Schema.RequiredMode.REQUIRED, example = "16090")
    private Long siteId;

    @Schema(description = "表单名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotBlank(message = "表单名称不能为空")
    private String name;

    @Schema(description = "同站点唯一编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "同站点唯一编码不能为空")
    @Pattern(regexp = "^[A-Za-z0-9_]+$", message = "唯一编码只能包含字母和数字和下划线")
    private String code;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    @Schema(description = "数据表")
    private String tableName;

    @Schema(description = "是否启用验证码", requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean needCaptcha;

    @Schema(description = "是否需要会员登录", requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean needLogin;

    @Schema(description = "唯一性规则限制（IP/浏览器指纹）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "唯一性规则限制（IP/浏览器指纹）不能为空")
    private String ruleLimit;

    @Schema(description = "备注", example = "你猜")
    private String remark;

    @Schema(description = "模板")
    private List<Map<String, String>> templates;

}