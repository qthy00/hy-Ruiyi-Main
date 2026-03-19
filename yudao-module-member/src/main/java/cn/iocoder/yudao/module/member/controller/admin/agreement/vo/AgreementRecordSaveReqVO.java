package cn.iocoder.yudao.module.member.controller.admin.agreement.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 用户签署协议记录新增/修改 Request VO")
@Data
public class AgreementRecordSaveReqVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "26022")
    private Long id;

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "2215")
    @NotEmpty(message = "用户ID不能为空")
    private String userId;

    @Schema(description = "协议内容id", requiredMode = Schema.RequiredMode.REQUIRED, example = "28421")
    @NotEmpty(message = "协议内容id不能为空")
    private String agreementId;

    @Schema(description = "协议标题")
    private String agreementTitle;

    @Schema(description = "是否已签署", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否已签署不能为空")
    private Boolean signed;

    @Schema(description = "签署时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "签署时间不能为空")
    private LocalDateTime signedTime;

    @Schema(description = "IP", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "IP不能为空")
    private String ip;

}