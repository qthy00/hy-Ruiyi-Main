package cn.iocoder.yudao.module.system.controller.admin.riskEvent.vo;

import cn.iocoder.yudao.module.system.enums.riskEvent.UserRiskTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 用户风险行为 Response VO")
@Data
@ExcelIgnoreUnannotated
public class UserRiskEventRespVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "10534")
    @ExcelProperty("索引ID")
    private Long id;

    @Schema(description = "所属用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "25655")
    @ExcelProperty("所属用户ID")
    private Long userId;

    @Schema(description = "用户类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("用户类型")
    private Integer userType;

    @Schema(description = "风险行为类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("风险行为类型")
    private UserRiskTypeEnum riskType;

    @Schema(description = "详细描述", example = "你猜")
    @ExcelProperty("详细描述")
    private String description;

    @Schema(description = "风险等级", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("风险等级")
    private Integer riskLevel;

    @Schema(description = "来源 IP地址", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("来源 IP地址")
    private String ip;

    @Schema(description = "UA字符串", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("UA字符串")
    private String userAgent;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}