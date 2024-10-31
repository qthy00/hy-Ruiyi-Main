package cn.iocoder.yudao.module.cms.controller.admin.infohardwarecpu.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - CPU信息分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class InfoHardwareCpuPageReqVO extends PageParam {

    @Schema(description = "硬件型号", example = "25539")
    private String deviceId;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

    @Schema(description = "品牌")
    private Integer brand;

    @Schema(description = "系列")
    private Integer series;

    @Schema(description = "上市时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] marketTime;

    @Schema(description = "发售价", example = "21347")
    private BigDecimal price;

    @Schema(description = "综合评分")
    private Integer score;

    @Schema(description = "单核分")
    private Integer sScore;

    @Schema(description = "多核分")
    private Integer mScore;

    @Schema(description = "当前底价", example = "23026")
    private BigDecimal minPrice;

    @Schema(description = "历史底价", example = "30189")
    private BigDecimal hMinPrice;

    @Schema(description = "主频")
    private BigDecimal frequency;

    @Schema(description = "睿频")
    private BigDecimal aFrequency;

    @Schema(description = "核心数")
    private Short coreNum;

    @Schema(description = "线程数")
    private Short threaNum;

    @Schema(description = "核心代号")
    private Integer coreCode;

    @Schema(description = "插槽类型", example = "2")
    private Integer slotType;

    @Schema(description = "制程")
    private Short process;

    @Schema(description = "超线程")
    private Integer thread;

    @Schema(description = "虚拟化")
    private Integer vm;

    @Schema(description = "64位")
    private Integer bit64;

}