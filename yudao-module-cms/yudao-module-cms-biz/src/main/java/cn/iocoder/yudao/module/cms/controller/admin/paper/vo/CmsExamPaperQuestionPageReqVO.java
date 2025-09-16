package cn.iocoder.yudao.module.cms.controller.admin.paper.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 试卷题目关联分页 Request VO")
@Data
public class CmsExamPaperQuestionPageReqVO extends PageParam {

    @Schema(description = "试卷表id", example = "7378")
    private Long paperId;

    @Schema(description = "题目id", example = "14715")
    private Long questionId;

    @Schema(description = "题型", example = "2")
    private Integer questionType;

    @Schema(description = "本题分值")
    private BigDecimal score;

    @Schema(description = "题目排序")
    private Short sort;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}