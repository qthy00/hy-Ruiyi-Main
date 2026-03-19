package cn.iocoder.yudao.module.member.controller.app.social.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "用户 APP - 社交绑定 Response VO")
@Data
public class AppSocialUserBindRespVO {

    @Schema(description = "社交openid")
    private String openid;

    // 社交账号已绑定的其他用户
    @Schema(description = "社交账号已绑定的其他用户")
    private Boolean isBindUser;

}