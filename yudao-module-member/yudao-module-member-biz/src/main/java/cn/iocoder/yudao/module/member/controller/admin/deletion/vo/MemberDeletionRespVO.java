package cn.iocoder.yudao.module.member.controller.admin.deletion.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 会员注销日志 Response VO")
@Data
@ExcelIgnoreUnannotated
public class MemberDeletionRespVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "31533")
    @ExcelProperty("索引ID")
    private Long id;

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "4978")
    @ExcelProperty("用户ID")
    private String userId;

    @Schema(description = "注销时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("注销时间")
    private LocalDateTime deletedAt;

    @Schema(description = "注销原因", example = "不对")
    @ExcelProperty("注销原因")
    private Integer reason;

    @Schema(description = "补充说明", requiredMode = Schema.RequiredMode.REQUIRED, example = "你猜")
    @ExcelProperty("补充说明")
    private String remark;

    @Schema(description = "IP", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("IP")
    private String ip;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}