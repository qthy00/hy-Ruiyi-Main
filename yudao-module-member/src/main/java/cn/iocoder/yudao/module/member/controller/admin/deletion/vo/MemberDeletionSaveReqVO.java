package cn.iocoder.yudao.module.member.controller.admin.deletion.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.Length;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 会员注销日志新增/修改 Request VO")
@Data
public class MemberDeletionSaveReqVO {

    @Schema(description = "手机验证码", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotEmpty(message = "手机验证码不能为空")
    @Length(min = 4, max = 6, message = "手机验证码长度为 4-6 位")
    @Pattern(regexp = "^[0-9]+$", message = "手机验证码必须都是数字")
    private String code;

    @Schema(description = "密码", requiredMode = Schema.RequiredMode.REQUIRED, example = "buzhidao")
    @NotEmpty(message = "密码不能为空")
    @Length(min = 4, max = 16, message = "密码长度为 4-16 位")
    private String password;

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "4978")
    private Long userId;

    @Schema(description = "注销时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime deletedAt;

    @Schema(description = "注销原因", example = "不对")
    private Integer reason;

    @Schema(description = "补充说明", requiredMode = Schema.RequiredMode.REQUIRED, example = "你猜")
    private String remark;

    @Schema(description = "IP", requiredMode = Schema.RequiredMode.REQUIRED)
    private String ip;

}