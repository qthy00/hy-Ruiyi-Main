package cn.iocoder.yudao.module.cms.controller.admin.infozone.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 专区管理分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class InfoZonePageReqVO extends PageParam {

    @Schema(description = "关联信息id", example = "26834")
    private String linkId;

    @Schema(description = "专区名称", example = "王五")
    private String name;

    @Schema(description = "信息默认是否审核")
    private Integer isChecked;

    @Schema(description = "是否开启评论")
    private Integer isOpenComment;

    @Schema(description = "是否开放投稿")
    private Integer isOpenContribute;

    @Schema(description = "状态", example = "1")
    private Integer status;

}