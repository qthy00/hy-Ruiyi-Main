package cn.iocoder.yudao.module.cms.controller.admin.infohardwarecpu.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.util.*;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;
import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.framework.excel.core.convert.DictConvert;

@Schema(description = "管理后台 - CPU信息 Response VO")
@Data
@ExcelIgnoreUnannotated
public class InfoHardwareCpuRespVO {

    @Schema(description = "索引id", requiredMode = Schema.RequiredMode.REQUIRED, example = "11776")
    @ExcelProperty("索引id")
    private Integer id;

    @Schema(description = "硬件型号", requiredMode = Schema.RequiredMode.REQUIRED, example = "25539")
    @ExcelProperty("硬件型号")
    private String deviceId;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "品牌")
    @ExcelProperty(value = "品牌", converter = DictConvert.class)
    @DictFormat("cms_hardware_cpu_brand") // TODO 代码优化：建议设置到对应的 DictTypeConstants 枚举类中
    private Integer brand;

    @Schema(description = "系列")
    @ExcelProperty(value = "系列", converter = DictConvert.class)
    @DictFormat("cms_hardware_cpu_series") // TODO 代码优化：建议设置到对应的 DictTypeConstants 枚举类中
    private Integer series;

    @Schema(description = "上市时间")
    @ExcelProperty("上市时间")
    private LocalDateTime marketTime;

    @Schema(description = "发售价", example = "21347")
    @ExcelProperty("发售价")
    private BigDecimal price;

    @Schema(description = "综合评分")
    @ExcelProperty("综合评分")
    private Integer score;

    @Schema(description = "单核分")
    @ExcelProperty("单核分")
    private Integer sScore;

    @Schema(description = "多核分")
    @ExcelProperty("多核分")
    private Integer mScore;

    @Schema(description = "当前底价", example = "23026")
    @ExcelProperty("当前底价")
    private BigDecimal minPrice;

    @Schema(description = "历史底价", example = "30189")
    @ExcelProperty("历史底价")
    private BigDecimal hMinPrice;

    @Schema(description = "主频")
    @ExcelProperty("主频")
    private BigDecimal frequency;

    @Schema(description = "睿频")
    @ExcelProperty("睿频")
    private BigDecimal aFrequency;

    @Schema(description = "核心数")
    @ExcelProperty("核心数")
    private Short coreNum;

    @Schema(description = "线程数")
    @ExcelProperty("线程数")
    private Short threaNum;

    @Schema(description = "核心代号")
    @ExcelProperty(value = "核心代号", converter = DictConvert.class)
    @DictFormat("cms_hardware_cpu_core") // TODO 代码优化：建议设置到对应的 DictTypeConstants 枚举类中
    private Integer coreCode;

    @Schema(description = "插槽类型", example = "2")
    @ExcelProperty(value = "插槽类型", converter = DictConvert.class)
    @DictFormat("cms_hardware_cpu_slot") // TODO 代码优化：建议设置到对应的 DictTypeConstants 枚举类中
    private Integer slotType;

    @Schema(description = "制程")
    @ExcelProperty("制程")
    private Short process;

    @Schema(description = "正常功耗")
    @ExcelProperty("正常功耗")
    private Short tdp;

    @Schema(description = "极限功耗")
    @ExcelProperty("极限功耗")
    private Short mtp;

    @Schema(description = "CPU配额")
    @ExcelProperty("CPU配额")
    private Short maxCpu;

    @Schema(description = "总线规格")
    @ExcelProperty("总线规格")
    private String bus;

    @Schema(description = "封装大小")
    @ExcelProperty("封装大小")
    private String packageSize;

    @Schema(description = "L2缓存")
    @ExcelProperty("L2缓存")
    private Short l2;

    @Schema(description = "L3缓存")
    @ExcelProperty("L3缓存")
    private Short l3;

    @Schema(description = "L4缓存")
    @ExcelProperty("L4缓存")
    private Short l4;

    @Schema(description = "容许温度")
    @ExcelProperty("容许温度")
    private Short tcase;

    @Schema(description = "通道数")
    @ExcelProperty("通道数")
    private Short memoryNum;

    @Schema(description = "极限容量")
    @ExcelProperty("极限容量")
    private String memoryMacCapacity;

    @Schema(description = "内存类型", example = "1")
    @ExcelProperty(value = "内存类型", converter = DictConvert.class)
    @DictFormat("cms_hardware_memory_type") // TODO 代码优化：建议设置到对应的 DictTypeConstants 枚举类中
    private Integer memoryType;

    @Schema(description = "支持内存")
    @ExcelProperty(value = "支持内存", converter = DictConvert.class)
    @DictFormat("cms_hardware_memory_frequency") // TODO 代码优化：建议设置到对应的 DictTypeConstants 枚举类中
    private List<String> memoryFrequency;

    @Schema(description = "超线程")
    @ExcelProperty(value = "超线程", converter = DictConvert.class)
    @DictFormat("IsSupport") // TODO 代码优化：建议设置到对应的 DictTypeConstants 枚举类中
    private Integer thread;

    @Schema(description = "虚拟化")
    @ExcelProperty(value = "虚拟化", converter = DictConvert.class)
    @DictFormat("IsSupport") // TODO 代码优化：建议设置到对应的 DictTypeConstants 枚举类中
    private Integer vm;

    @Schema(description = "64位")
    @ExcelProperty(value = "64位", converter = DictConvert.class)
    @DictFormat("IsSupport") // TODO 代码优化：建议设置到对应的 DictTypeConstants 枚举类中
    private Integer bit64;

    @Schema(description = "指令集")
    @ExcelProperty("指令集")
    private String iSet;

}