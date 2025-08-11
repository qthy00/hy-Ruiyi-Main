package cn.iocoder.yudao.module.member.controller.admin.expconfig.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 指定行为，获取奖励配置表分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ExpConfigPageReqVO extends PageParam {

    @Schema(description = "操作项唯一标识", example = "2")
    private String opType;

    @Schema(description = "等级类型", example = "1")
    private String levelType;

    @Schema(description = "经验值")
    private Integer exp;

    @Schema(description = "每日经验值生效次数上限")
    private Integer dayLimit;

    @Schema(description = "总经验值生效次数上限")
    private Integer totalLimit;

    @Schema(description = "状态", example = "1")
    private Boolean status;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

    @Schema(description = "删除时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] deletedTime;

}