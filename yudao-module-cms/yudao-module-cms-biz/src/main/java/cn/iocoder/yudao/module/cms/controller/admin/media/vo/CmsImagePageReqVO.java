package cn.iocoder.yudao.module.cms.controller.admin.media.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 图片分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsImagePageReqVO extends PageParam {

    @Schema(description = "所属站点ID", example = "24642")
    private Long siteId;

    @Schema(description = "所属内容ID", example = "12360")
    private Long contentId;

    @Schema(description = "图片标题")
    private String title;

    @Schema(description = "图片摘要", example = "你说的对")
    private String description;

    @Schema(description = "图片原文件名", example = "李四")
    private String fileName;

    @Schema(description = "图片路径")
    private String path;

    @Schema(description = "图片类型", example = "2")
    private String imageType;

    @Schema(description = "图片文件大小")
    private Long fileSize;

    @Schema(description = "图片宽度")
    private Integer width;

    @Schema(description = "图片高度")
    private Integer height;

    @Schema(description = "跳转链接", example = "https://www.qthy.cc")
    private String redirectUrl;

    @Schema(description = "点击量", example = "12734")
    private String hitCount;

    @Schema(description = "排序字段")
    private Long sortFlag;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

    @Schema(description = "备注", example = "你猜")
    private String remark;

}