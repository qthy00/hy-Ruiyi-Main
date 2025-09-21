package cn.iocoder.yudao.module.cms.member.controller.app.qBank.record.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2024-09-14 0:05
 **/
@Data
public class AppQuestionRecordsReqVO {

    private Long questionId;

    private String userAnswer;

    private Boolean correct;
}
