package cn.iocoder.yudao.module.activation.controller.admin.code.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 激活码主分页 Request VO")
@Data
public class ActivationCodePageReqVO extends PageParam {

    @Schema(description = "所属批次ID", example = "15301")
    private Long batchId;

    @Schema(description = "状态", example = "1")
    private Integer status;

    @Schema(description = "销售时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] soldTime;

}