package cn.iocoder.yudao.module.cms.controller.admin.content.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 内容信息分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsContentPageReqVO extends PageParam {

    @Schema(description = "用户ID", example = "31999")
    private Long userId;

    @Schema(description = "所属站点", example = "31999")
    private Long siteId;

    @Schema(description = "所属栏目ID", example = "31999")
    private Long catalogId;

    @Schema(description = "父级栏目", example = "2")
    private String catalogAncestors;

    @Schema(description = "内容类型", example = "2")
    private String contentType;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "副标题")
    private String subTitle;

    @Schema(description = "是否原创")
    private Boolean original;

    @Schema(description = "状态", example = "2")
    private String status;

    @Schema(description = "排序字段")
    private String sorts;

    @Schema(description = "开始时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

    @Schema(description = "题目选项")
    private String options;

    @Schema(description = "答案")
    private String answer;

    @Schema(description = "解析")
    private String analysis;

    @Schema(description = "考点")
    private String point;

    @Schema(description = "类型")
    private String type;

    @Schema(description = "是否已分配科目")
    private Integer subjected;

    @Schema(description = "科目id")
    private Long subjectId;

    @Schema(description = "所属章节")
    private Long chapterId;

    @Schema(description = "所属小节")
    private Long sectionId;

}