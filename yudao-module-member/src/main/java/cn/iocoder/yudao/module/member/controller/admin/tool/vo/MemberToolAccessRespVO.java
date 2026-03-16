package cn.iocoder.yudao.module.member.controller.admin.tool.vo;

import cn.iocoder.yudao.module.member.dal.dataobject.tool.MemberToolAccessDO;
import cn.iocoder.yudao.module.member.enums.tool.ToolAccessTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 用户工具访问权限 Response VO")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemberToolAccessRespVO {

    @Schema(description = "工具ID")
    private boolean toolId;

    @Schema(description = "用户是否有工具的访问权限")
    private boolean hasAccess;

    @Schema(description = "权限类型：lifetime, subscription, count, trial")
    private String type;

    @Schema(description = "剩余次数", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer remainingUses;

    @Schema(description = "免费试用剩余次数")
    private Integer trialUsesLeft;

    @Schema(description = "到期时间")
    private LocalDateTime expiredAt;


    public static MemberToolAccessRespVO from(MemberToolAccessDO access) {
        boolean available = switch (access.getAccessType()) {
            case "lifetime" -> true;
            case "subscription" -> access.getExpiredAt().isAfter(LocalDateTime.now());
            case "count", "trial" -> access.getRemainingUses() != null && access.getRemainingUses() > 0;
            default -> throw new IllegalStateException("Unexpected value: " + access.getAccessType());
        };

        return MemberToolAccessRespVO.builder()
                .hasAccess(available)
                .type(access.getAccessType().toLowerCase())
                .remainingUses(Objects.equals(access.getAccessType(), ToolAccessTypeEnum.COUNT.getName()) ? access.getRemainingUses() : null)
                .trialUsesLeft(Objects.equals(access.getAccessType(), ToolAccessTypeEnum.TRIAL.getName()) ? access.getRemainingUses() : null)
                .expiredAt(access.getExpiredAt())
                .build();
    }

    public static MemberToolAccessRespVO free() {
        return MemberToolAccessRespVO.builder()
                .hasAccess(true)
                .type("free")
                .build();
    }


}