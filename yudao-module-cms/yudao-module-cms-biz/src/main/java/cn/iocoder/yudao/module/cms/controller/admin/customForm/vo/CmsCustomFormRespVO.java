package cn.iocoder.yudao.module.cms.controller.admin.customForm.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 自定义表单 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsCustomFormRespVO {

    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "8418")
    @ExcelProperty("ID")
    private Long id;

    @Schema(description = "站点ID ", requiredMode = Schema.RequiredMode.REQUIRED, example = "16090")
    @ExcelProperty("站点ID ")
    private Long siteId;

    @Schema(description = "关联元数据模型ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "6952")
    @ExcelProperty("关联元数据模型ID")
    private Long modelId;

    @Schema(description = "表单名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @ExcelProperty("表单名称")
    private String name;

    @Schema(description = "同站点唯一编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("同站点唯一编码")
    private String code;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("状态")
    private Integer status;

    @Schema(description = "模板")
    @ExcelProperty("模板")
    private List<Map<String, String>> templates;

    @Schema(description = "是否启用验证码", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否启用验证码")
    private Boolean needCaptcha;

    @Schema(description = "是否需要会员登录", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否需要会员登录")
    private Boolean needLogin;

    @Schema(description = "唯一性规则限制（IP/浏览器指纹）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("唯一性规则限制（IP/浏览器指纹）")
    private String ruleLimit;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "备注", example = "你猜")
    @ExcelProperty("备注")
    private String remark;

}