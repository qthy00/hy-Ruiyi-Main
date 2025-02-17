package cn.iocoder.yudao.module.cms.controller.admin.publishPipe.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 发布通道分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsPublishPipePageReqVO extends PageParam {

    @Schema(description = "站点ID", example = "3349")
    private Long siteId;

    @Schema(description = "发布点名称", example = "王五")
    private String name;

    @Schema(description = "发布点编码（同站点唯一标识）")
    private String code;

    @Schema(description = "状态 0 启用 1 关闭 ", example = "2")
    private Integer status;

    @Schema(description = "排序")
    private Long sort;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

    @Schema(description = "备注", example = "你说的对")
    private String remark;

}