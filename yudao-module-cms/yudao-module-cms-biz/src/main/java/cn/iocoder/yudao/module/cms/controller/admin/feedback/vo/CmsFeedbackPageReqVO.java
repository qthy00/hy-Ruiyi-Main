package cn.iocoder.yudao.module.cms.controller.admin.feedback.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 用户反馈分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsFeedbackPageReqVO extends PageParam {

    @Schema(description = "用户ID", example = "16309")
    private Long userId;

    @Schema(description = "用户昵称", example = "赵六")
    private String userNickname;

    @Schema(description = "是否匿名")
    private Boolean anonymous;

    @Schema(description = "错误类型", example = "1")
    private Integer type;

    @Schema(description = "关联信息ID", example = "16360")
    private Long dataId;

    @Schema(description = "反馈内容")
    private String text;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}