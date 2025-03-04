package cn.iocoder.yudao.module.cms.controller.admin.media.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 音频 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsAudioRespVO {

    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "20865")
    @ExcelProperty("ID")
    private Long id;

    @Schema(description = "所属内容ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "22863")
    @ExcelProperty("所属内容ID")
    private Long contentId;

    @Schema(description = "所属站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "12119")
    @ExcelProperty("所属站点ID")
    private Long siteId;

    @Schema(description = "音频标题", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("音频标题")
    private String title;

    @Schema(description = "作者")
    @ExcelProperty("作者")
    private String author;

    @Schema(description = "简介", example = "你猜")
    @ExcelProperty("简介")
    private String description;

    @Schema(description = "类型", example = "1")
    @ExcelProperty("类型")
    private String type;

    @Schema(description = "音频文件路径", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("音频文件路径")
    private String path;

    @Schema(description = "文件大小")
    @ExcelProperty("文件大小")
    private Long fileSize;

    @Schema(description = "格式")
    @ExcelProperty("格式")
    private String format;

    @Schema(description = "时长")
    @ExcelProperty("时长")
    private Long duration;

    @Schema(description = "编码方式")
    @ExcelProperty("编码方式")
    private String decoder;

    @Schema(description = "声道数")
    @ExcelProperty("声道数")
    private Integer channels;

    @Schema(description = "比特率")
    @ExcelProperty("比特率")
    private Integer bitRate;

    @Schema(description = "采样率")
    @ExcelProperty("采样率")
    private Integer samplingRate;

    @Schema(description = "排序字段", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("排序字段")
    private Integer sortFlag;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "备注", example = "随便")
    @ExcelProperty("备注")
    private String remark;

}