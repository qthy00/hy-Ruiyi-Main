package cn.iocoder.yudao.module.cms.member.controller.app.qBank.paper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author Lilia
 * @Description 考试信息
 * @date 2024-06-16 15:30
 **/
@Data
@Schema(description = "用户 APP - 考试报告 Response VO")
public class AppPaperSubmitRespVO {

    @Schema(description = "试卷ID")
    private Long userPaperId;

    @Schema(description = "试卷ID")
    private Long paperId;

    @Schema(description = "状态")
    private String status;

}


