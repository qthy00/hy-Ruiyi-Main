package cn.iocoder.yudao.module.cms.controller.admin.model.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 内容模型字段分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsModelFieldPageReqVO extends PageParam {

    @Schema(description = "所属模型ID", example = "16640")
    private Long modelId;

    @Schema(description = "字段名称", example = "芋艿")
    private String name;

    @Schema(description = "字段唯一标识编码")
    private String code;

}