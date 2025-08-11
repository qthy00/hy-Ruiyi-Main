package cn.iocoder.yudao.module.member.controller.app.securityScoreConfig.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/5/22 04:44
 **/
@Schema(description = "用户APP - 账户安全等级分值 Response VO")
@Data
public class AppSecurityScoreRespVO {

    @Schema(description = "总分", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer totalScore;

    @Schema(description = "等级", requiredMode = Schema.RequiredMode.REQUIRED)
    private String level; // 优秀、良好、低

    @Schema(description = "安全项")
    private List<SecurityItemStatus> items;



    @Data
    public static class SecurityItemStatus {

        @Schema(description = "键", requiredMode = Schema.RequiredMode.REQUIRED)
        private String key;

        @Schema(description = "值", requiredMode = Schema.RequiredMode.REQUIRED)
        private String value;

        @Schema(description = "安全项", requiredMode = Schema.RequiredMode.REQUIRED)
        private String item;

        @Schema(description = "分值", requiredMode = Schema.RequiredMode.REQUIRED)
        private int score;

        @Schema(description = "是否启用", requiredMode = Schema.RequiredMode.REQUIRED)
        private boolean enabled;
    }
}
