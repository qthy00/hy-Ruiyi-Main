package cn.iocoder.yudao.module.member.controller.app.device.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/5/22 04:44
 **/
@Schema(description = "用户APP - 账户安全等级分值 Response VO")
@Data
public class TrustDeviceRespVO {

    @Schema(description = "id")
    @NotNull
    private Long id;

    @Schema(description = "是否信任")
    @NotNull
    private Boolean trusted; // 优秀、良好、低




}
