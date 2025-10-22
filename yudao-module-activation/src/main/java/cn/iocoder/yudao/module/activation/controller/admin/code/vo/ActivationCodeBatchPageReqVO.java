package cn.iocoder.yudao.module.activation.controller.admin.code.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 激活码批次分页 Request VO")
@Data
public class ActivationCodeBatchPageReqVO extends PageParam {


    @Schema(description = "批次名称", example = "李四")
    private String name;

    @Schema(description = "状态", example = "1")
    private Integer status;

    @Schema(description = "商户ID", example = "1")
    private String userId;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}