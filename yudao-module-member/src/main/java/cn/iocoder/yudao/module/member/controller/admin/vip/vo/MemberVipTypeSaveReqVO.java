package cn.iocoder.yudao.module.member.controller.admin.vip.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Schema(description = "管理后台 - 会员VIP类型新增/修改 Request VO")
@Data
public class MemberVipTypeSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "20041")
    private Long id;

    @Schema(description = "VIP名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotEmpty(message = "VIP名称不能为空")
    private String name;

    @Schema(description = "有效天数")
    private Integer durationDays;

    @Schema(description = "VIP费用", example = "18454")
    private BigDecimal price;

    @Schema(description = "权限列表，JSON格式，包含功能权限标识")
    private String permissions;

    @Schema(description = "状态", example = "2")
    private Boolean status;

    @Schema(description = "排序权重")
    private Integer sort;

    @Schema(description = "备注", example = "你猜")
    private String remark;

    @Schema(description = "站点ID")
    private Long siteId;
}