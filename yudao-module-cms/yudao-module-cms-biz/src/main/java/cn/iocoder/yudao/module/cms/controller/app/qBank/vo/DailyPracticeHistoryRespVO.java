package cn.iocoder.yudao.module.cms.controller.app.qBank.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * APP - 每日一练历史记录响应 VO
 *
 * @author Lilia
 */
@Schema(description = "APP - 每日一练历史记录响应 VO")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyPracticeHistoryRespVO {

    @Schema(description = "前6日历史记录列表")
    private List<DailyPracticeRecord> records;

    /**
     * 单日练习记录
     */
    @Schema(description = "单日练习记录")
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DailyPracticeRecord {

        @Schema(description = "日期", requiredMode = Schema.RequiredMode.REQUIRED, example = "2026-03-18")
        private LocalDate date;

        @Schema(description = "是否已完成", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
        private Boolean completed;

        @Schema(description = "是否可补做", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
        private Boolean canMakeUp;

        @Schema(description = "题目数量", example = "10")
        private Integer questionCount;

        @Schema(description = "正确率（百分比）", example = "80.0")
        private Double correctRate;
    }
}
