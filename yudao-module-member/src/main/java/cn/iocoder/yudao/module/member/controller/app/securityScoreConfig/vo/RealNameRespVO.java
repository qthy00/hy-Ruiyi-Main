package cn.iocoder.yudao.module.member.controller.app.securityScoreConfig.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/5/22 04:44
 **/
@Schema(description = "用户APP - 账户安全等级分值 Response VO")
@Data
public class RealNameRespVO {

    @Schema(description = "姓名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "身份证号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String idCard; // 优秀、良好、低




}
