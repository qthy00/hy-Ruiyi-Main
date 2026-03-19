package cn.iocoder.yudao.module.cms.controller.app.subject.vo;

import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.CmsSubjectWithChapterVO;
import cn.iocoder.yudao.module.cms.dal.dto.PaperTypeDistributionDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Lilia
 * @Description 考试信息
 * @date 2024-06-16 15:30
 **/
@Data
@Schema(description = "用户 APP - 考试信息 Response VO")
public class AppCmsPaperInfoRespVO {

    @Schema(description = "考试时间")
    private LocalDateTime examTimes;

    @Schema(description = "查分时间")
    private LocalDateTime scoreTimes;

    @Schema(description = "报名时间")
    private LocalDateTime[] registerTimes;

    @Schema(description = "题型信息")
    private List<PaperTypeDistributionDTO> questionInfo;

    @Schema(description = "通过条件")
    private CmsSubjectWithChapterVO.Condition condition;

}
