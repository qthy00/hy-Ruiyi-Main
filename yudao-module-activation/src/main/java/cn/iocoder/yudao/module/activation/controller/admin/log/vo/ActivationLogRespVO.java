package cn.iocoder.yudao.module.activation.controller.admin.log.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import cn.idev.excel.annotation.*;

@Schema(description = "管理后台 - 激活码操作日志 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ActivationLogRespVO {

    @Schema(description = "日志主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "19741")
    @ExcelProperty("日志主键")
    private Long id;

    @Schema(description = "激活码ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "4858")
    @ExcelProperty("激活码ID")
    private Long codeId;

    @Schema(description = "激活用户id", requiredMode = Schema.RequiredMode.REQUIRED, example = "32")
    @ExcelProperty("激活用户id")
    private Long userId;

    @Schema(description = "工具id", requiredMode = Schema.RequiredMode.REQUIRED, example = "9070")
    @ExcelProperty("工具id")
    private Long toolId;

    @Schema(description = "商户id", requiredMode = Schema.RequiredMode.REQUIRED, example = "5170")
    @ExcelProperty("商户id")
    private Long merchantId;

    @Schema(description = "用户类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("用户类型")
    private Integer userType;

    @Schema(description = "操作类型", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("操作类型")
    private Integer action;

    @Schema(description = "操作详情（失败原因、系统提示等）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("操作详情（失败原因、系统提示等）")
    private String actionDetail;

    @Schema(description = "用户操作时的 IP 地址")
    @ExcelProperty("用户操作时的 IP 地址")
    private String ip;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}