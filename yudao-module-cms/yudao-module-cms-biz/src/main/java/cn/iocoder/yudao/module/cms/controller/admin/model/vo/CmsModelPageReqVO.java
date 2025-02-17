package cn.iocoder.yudao.module.cms.controller.admin.model.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 内容模型分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsModelPageReqVO extends PageParam {

    @Schema(description = "模型分类", example = "2")
    private String ownerType;

    @Schema(description = "模型分类关联ID", example = "3263")
    private String ownerId;

    @Schema(description = "模型名称", example = "赵六")
    private String name;

    @Schema(description = "唯一标识编码")
    private String code;

    @Schema(description = "模型数据保存表名", example = "张三")
    private String tableName;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

    @Schema(description = "备注", example = "你说的对")
    private String remark;

}