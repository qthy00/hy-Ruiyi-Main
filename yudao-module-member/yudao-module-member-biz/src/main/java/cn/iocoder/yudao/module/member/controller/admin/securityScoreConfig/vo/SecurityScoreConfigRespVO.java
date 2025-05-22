package cn.iocoder.yudao.module.member.controller.admin.securityScoreConfig.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 账户安全等级分值配置 Response VO")
@Data
@ExcelIgnoreUnannotated
public class SecurityScoreConfigRespVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "12111")
    @ExcelProperty("索引ID")
    private Long id;

    @Schema(description = "配置项编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("配置项编码")
    private String code;

    @Schema(description = "是否启用", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否启用")
    private Boolean enabled;

    @Schema(description = "配置项名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "赵六")
    @ExcelProperty("配置项名称")
    private String name;

    @Schema(description = "分值", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("分值")
    private Integer score;

    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("排序")
    private Integer sort;

    @Schema(description = "备注", requiredMode = Schema.RequiredMode.REQUIRED, example = "你说的对")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}