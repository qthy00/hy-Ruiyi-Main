package cn.iocoder.yudao.module.cms.controller.admin.media.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 音频新增/修改 Request VO")
@Data
public class CmsAudioSaveReqVO {

    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "20865")
    private Long id;

    @Schema(description = "所属内容ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "22863")
    @NotNull(message = "所属内容ID不能为空")
    private Long contentId;

    @Schema(description = "所属站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "12119")
    @NotNull(message = "所属站点ID不能为空")
    private Long siteId;

    @Schema(description = "音频标题", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "音频标题不能为空")
    private String title;

    @Schema(description = "作者")
    private String author;

    @Schema(description = "简介", example = "你猜")
    private String description;

    @Schema(description = "类型", example = "1")
    private String type;

    @Schema(description = "音频文件路径", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "音频文件路径不能为空")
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

    @Schema(description = "排序字段", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "排序字段不能为空")
    private Integer sortFlag;

    @Schema(description = "备注", example = "随便")
    private String remark;

}