package cn.iocoder.yudao.module.member.controller.app.auth.vo;

import cn.iocoder.yudao.framework.common.validation.InEnum;
import cn.iocoder.yudao.module.system.enums.sms.SmsSceneEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import lombok.Data;
import lombok.experimental.Accessors;

@Schema(description = "用户 APP - 发送邮件验证码 Request VO")
@Data
@Accessors(chain = true)
public class AppAuthEmailSendReqVO {

    @Schema(description = "邮件号", example = "15601691234")
    @Email
    private String email;

    @Schema(description = "发送场景,对应 SmsSceneEnum 枚举", example = "1")
    @InEnum(SmsSceneEnum.class)
    private Integer scene;

}
