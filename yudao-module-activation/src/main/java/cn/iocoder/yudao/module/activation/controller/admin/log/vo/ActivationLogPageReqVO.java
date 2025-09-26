package cn.iocoder.yudao.module.activation.controller.admin.log.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 激活码操作日志分页 Request VO")
@Data
public class ActivationLogPageReqVO extends PageParam {

    @Schema(description = "激活码ID", example = "4858")
    private Long codeId;

    @Schema(description = "激活用户id", example = "32")
    private Long userId;

    @Schema(description = "工具id", example = "9070")
    private Long toolId;

    @Schema(description = "商户id", example = "5170")
    private Long merchantId;

    @Schema(description = "用户类型", example = "1")
    private Integer userType;

    @Schema(description = "操作类型")
    private Integer action;

    @Schema(description = "操作详情（失败原因、系统提示等）")
    private String actionDetail;

    @Schema(description = "用户操作时的 IP 地址")
    private String ip;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}