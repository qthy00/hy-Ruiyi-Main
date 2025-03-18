package cn.iocoder.yudao.module.search.controller.admin.model.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 索引模型字段分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class SearchIndexModelFieldPageReqVO extends PageParam {

    @Schema(description = "所属模型ID", example = "5441")
    private Long modelId;

    @Schema(description = "字段标签")
    private String fieldLabel;

    @Schema(description = "字段名", example = "赵六")
    private String fieldName;

    @Schema(description = "是否主键")
    private String primaryKey;

    @Schema(description = "字段类型", example = "2")
    private String fieldType;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

    @Schema(description = "备注", example = "你猜")
    private String remark;

}