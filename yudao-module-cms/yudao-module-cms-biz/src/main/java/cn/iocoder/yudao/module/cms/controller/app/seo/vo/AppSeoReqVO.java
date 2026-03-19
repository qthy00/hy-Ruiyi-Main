package cn.iocoder.yudao.module.cms.controller.app.seo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2024-09-16 1:21
 **/
@Schema(description = "APP - 百度api推送 Request VO")
@Data
public class AppSeoReqVO {

    @Schema(description = "域名")
    @NotEmpty(message = "域名不能为空")
    private String domain;

    @Schema(description = "路径")
    @NotEmpty(message = "token不能为空")
    private String path;

    @Schema(description = "token")
    @NotEmpty(message = "token不能为空")
    private String token;

}
