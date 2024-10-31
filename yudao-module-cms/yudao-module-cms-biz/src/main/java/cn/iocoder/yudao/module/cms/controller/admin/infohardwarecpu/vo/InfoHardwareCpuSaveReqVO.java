package cn.iocoder.yudao.module.cms.controller.admin.infohardwarecpu.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - CPU信息新增/修改 Request VO")
@Data
public class InfoHardwareCpuSaveReqVO {

    @Schema(description = "索引id", requiredMode = Schema.RequiredMode.REQUIRED, example = "11776")
    private Integer id;

    @Schema(description = "硬件型号", requiredMode = Schema.RequiredMode.REQUIRED, example = "25539")
    @NotEmpty(message = "硬件型号不能为空")
    private String deviceId;

    @Schema(description = "品牌")
    private Integer brand;

    @Schema(description = "系列")
    private Integer series;

    @Schema(description = "上市时间")
    private LocalDateTime marketTime;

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

    @Schema(description = "正常功耗")
    private Short tdp;

    @Schema(description = "极限功耗")
    private Short mtp;

    @Schema(description = "CPU配额")
    private Short maxCpu;

    @Schema(description = "总线规格")
    private String bus;

    @Schema(description = "封装大小")
    private String packageSize;

    @Schema(description = "L2缓存")
    private Short l2;

    @Schema(description = "L3缓存")
    private Short l3;

    @Schema(description = "L4缓存")
    private Short l4;

    @Schema(description = "容许温度")
    private Short tcase;

    @Schema(description = "通道数")
    private Short memoryNum;

    @Schema(description = "极限容量")
    private String memoryMacCapacity;

    @Schema(description = "内存类型", example = "1")
    private Integer memoryType;

    @Schema(description = "支持内存")
    private List<String> memoryFrequency;

    @Schema(description = "内存描述")
    private String memoryOther;

    @Schema(description = "超线程")
    private Integer thread;

    @Schema(description = "虚拟化")
    private Integer vm;

    @Schema(description = "64位")
    private Integer bit64;

    @Schema(description = "指令集")
    private String iSet;

    @Schema(description = "其他描述")
    private String other;

}