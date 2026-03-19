package cn.iocoder.yudao.module.member.controller.app.agreement.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "APP - 用户协议 Response VO")
@Data
public class AgreementRespVO {

    @Schema(description = "协议标题")
    private String title;

    @Schema(description = "协议版本")
    private String content;

    @Schema(description = "是否已签署")
    private Boolean signed;

}