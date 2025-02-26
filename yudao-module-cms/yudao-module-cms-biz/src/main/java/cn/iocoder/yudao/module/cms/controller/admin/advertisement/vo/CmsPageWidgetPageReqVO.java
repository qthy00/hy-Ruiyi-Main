package cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo;

import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 页面部件分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsPageWidgetPageReqVO extends PageParam {

    @Schema(description = "所属站点ID", example = "19188")
    private Long siteId;

    @Schema(description = "所属栏目ID", example = "21196")
    private Long catalogId;

    @Schema(description = "栏目父ID合集")
    private String catalogAncestors;

    @Schema(description = "类型ID", example = "1")
    private String type;

    @Schema(description = "名称", example = "王五")
    private String name;

    @Schema(description = "编码")
    private String code;

    @Schema(description = "状态", example = "1")
    private Integer status;

    @Schema(description = "发布通道编码")
    private String publishPipeCode;

    @Schema(description = "模板")
    private String template;

    @Schema(description = "发布目录")
    private String path;

    @Schema(description = "页面部件内容")
    private String content;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

    @Schema(description = "备注", example = "你猜")
    private String remark;

}