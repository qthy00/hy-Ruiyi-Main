package cn.iocoder.yudao.module.system.api.social.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/9/1 10:38
 **/
@Data
public class SocialUserBindDTO {

    @Schema(description = "社交openid")
    private String openid;

    // 社交账号已绑定的其他用户
    @Schema(description = "社交账号已绑定的其他用户")
    private Boolean isBindUser;

}
