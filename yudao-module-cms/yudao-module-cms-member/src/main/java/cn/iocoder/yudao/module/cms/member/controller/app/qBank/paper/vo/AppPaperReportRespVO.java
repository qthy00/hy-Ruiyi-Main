package cn.iocoder.yudao.module.cms.member.controller.app.qBank.paper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Lilia
 * @Description 考试信息
 * @date 2024-06-16 15:30
 **/
@Data
@Schema(description = "用户 APP - 考试报告 Response VO")
public class AppPaperReportRespVO {

    @Schema(description = "试卷ID")
    private Long userPaperId;

    @Schema(description = "试卷ID")
    private Long paperId;

    @Schema(description = "试卷标题")
    private String paperTitle;

    @Schema(description = "得分")
    private BigDecimal score;

    @Schema(description = "开考时间")
    private LocalDateTime startTime;

    @Schema(description = "总分")
    private BigDecimal totalScore;

    @Schema(description = "平均分")
    private BigDecimal avgScore;

    @Schema(description = "相较分")
    private BigDecimal relativeScore;

    @Schema(description = "耗时（毫秒）")
    private Long spendTime;

    @Schema(description = "排名")
    private String rank;

    @Schema(description = "完成率")
    private BigDecimal completionRate;

    @Schema(description = "题型分布")
    private List<Distribution> distribution;

    @Schema(description = "正确率")
    private BigDecimal accuracy;

    @Schema(description = "总题数")
    private Integer totalAmount;

    @Schema(description = "错误题数")
    private Integer incorrectAmount;

    @Schema(description = "章节错题分布")
    private List<ChapterError> chapterErrorList;

    @Schema(description = "状态")
    private String status;


    @Data
    @Schema(description = "题型分布")
    public static class Distribution {

        @Schema(description = "题型")
        private Integer type;

        @Schema(description = "题型显示名称")
        private String displayName;

        @Schema(description = "数量")
        private Integer count;

        @Schema(description = "每题得分")
        private BigDecimal score;

        @Schema(description = "总分")
        private BigDecimal totalScore;

        @Schema(description = "得分")
        private BigDecimal obtainScore;

        @Schema(description = "耗时")
        private Integer time;

        @Schema(description = "正确率")
        private BigDecimal accuracy;



    }

    @Data
    @Schema(description = "章节错题分布")
    public static class ChapterError {
        @Schema(description = "章节ID")
        private Long chapterId;

        @Schema(description = "章节名称")
        private String chapterName;

        @Schema(description = "错误题数")
        private Integer errorCount;
    }
}


