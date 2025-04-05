package cn.iocoder.yudao.module.member.controller.admin.vip.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 会员VIP类型 Response VO")
@Data
@ExcelIgnoreUnannotated
public class MemberVipTypeRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "20041")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "VIP名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @ExcelProperty("VIP名称")
    private String name;

    @Schema(description = "有效天数")
    @ExcelProperty("有效天数")
    private Integer durationDays;

    @Schema(description = "VIP费用", example = "18454")
    @ExcelProperty("VIP费用")
    private BigDecimal price;

    @Schema(description = "权限列表，JSON格式，包含功能权限标识")
    @ExcelProperty("权限列表，JSON格式，包含功能权限标识")
    private String permissions;

    @Schema(description = "状态", example = "2")
    @ExcelProperty("状态")
    private Integer status;

    @Schema(description = "排序权重")
    @ExcelProperty("排序权重")
    private Integer sort;

    @Schema(description = "备注", example = "你猜")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}