package cn.iocoder.yudao.module.cms.controller.admin.media.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 音频分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsAudioPageReqVO extends PageParam {

    @Schema(description = "所属内容ID", example = "22863")
    private Long contentId;

    @Schema(description = "所属站点ID", example = "12119")
    private Long siteId;

    @Schema(description = "音频标题")
    private String title;

    @Schema(description = "作者")
    private String author;

    @Schema(description = "简介", example = "你猜")
    private String description;

    @Schema(description = "类型", example = "1")
    private String type;

    @Schema(description = "音频文件路径")
    private String path;

    @Schema(description = "文件大小")
    private Long fileSize;

    @Schema(description = "格式")
    private String format;

    @Schema(description = "时长")
    private Long duration;

    @Schema(description = "编码方式")
    private String decoder;

    @Schema(description = "声道数")
    private Integer channels;

    @Schema(description = "比特率")
    private Integer bitRate;

    @Schema(description = "采样率")
    private Integer samplingRate;

    @Schema(description = "排序字段")
    private Integer sortFlag;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

    @Schema(description = "备注", example = "随便")
    private String remark;

}