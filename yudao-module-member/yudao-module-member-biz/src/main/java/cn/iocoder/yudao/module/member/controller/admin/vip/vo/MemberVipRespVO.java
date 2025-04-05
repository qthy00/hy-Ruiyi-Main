package cn.iocoder.yudao.module.member.controller.admin.vip.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 会员VIP管理 Response VO")
@Data
@ExcelIgnoreUnannotated
public class MemberVipRespVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "8647")
    @ExcelProperty("主键")
    private Long id;

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "22717")
    @ExcelProperty("用户ID")
    private Long userId;

    @Schema(description = "VIP类型，字典设置", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("VIP类型，字典设置")
    private Integer type;

    @Schema(description = "状态（0-正常 1-停用）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("状态（0-正常 1-停用）")
    private Boolean status;

    @Schema(description = "有效期开始时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("有效期开始时间")
    private LocalDateTime startTime;

    @Schema(description = "有效期结束时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("有效期结束时间")
    private LocalDateTime endTime;

    @Schema(description = "备注", example = "随便")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}