package cn.iocoder.yudao.module.cms.controller.admin.template.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 模板管理分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsTemplatePageReqVO extends PageParam {

    @Schema(description = "站点ID", example = "30127")
    private Long siteId;

    @Schema(description = "发布通道编码")
    private String publishPipeCode;

    @Schema(description = "模板路径")
    private String path;

    @Schema(description = "模板内容")
    private byte[] content;

    @Schema(description = "模板文件大小")
    private Integer filesize;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

    @Schema(description = "备注", example = "你猜")
    private String remark;

}