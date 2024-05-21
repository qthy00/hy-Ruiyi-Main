package cn.iocoder.yudao.module.cms.controller.admin.config.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.util.*;

import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * @author Lilia
 * @Description
 * @date 2024-05-19 4:50
 **/
@Schema(description = "管理后台 - 组合数据详情分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsSettingsGroupDataPageReqVO extends PageParam {

    @Schema(description = "数据组id", example = "18131")
    private Long id;

    @Schema(description = "对应的数据组id", example = "18131")
    private Long gid;

    @Schema(description = "状态（1：开启；2：关闭；）", example = "2")
    private Boolean status;

}