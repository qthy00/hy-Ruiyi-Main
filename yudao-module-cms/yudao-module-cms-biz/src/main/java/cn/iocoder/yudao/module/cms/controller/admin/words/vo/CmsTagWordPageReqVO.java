package cn.iocoder.yudao.module.cms.controller.admin.words.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 标签词分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsTagWordPageReqVO extends PageParam {

    @Schema(description = "分组ID", example = "6541")
    private Long groupId;

    @Schema(description = "词汇")
    private String word;

    @Schema(description = "所有者")
    private String owner;

}