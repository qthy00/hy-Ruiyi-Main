package cn.iocoder.yudao.module.cms.member.controller.app.qBank.paper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2024-09-16 1:21
 **/
@Schema(description = "APP - 用户错题集目录请求 Request VO")
@Data
public class AppGenerateReportReqVO {

    @Schema(description = "用户答卷记录id")
    @NotNull
    private Long memberPaperId;

    @NotNull
    @Schema(description = "试卷id")
    private Long paperId;

    @Schema(description = "用户id")
    private Long userId;

}
