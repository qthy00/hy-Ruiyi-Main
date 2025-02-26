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

    @Schema(description = "所属站点ID", example = "18640")
    private Long siteId;

    @Schema(description = "所属栏目ID", example = "31999")
    private Long catalogId;

    @Schema(description = "所属栏目祖级IDs")
    private String catalogAncestors;

    @Schema(description = "所属顶级栏目ID")
    private Long topCatalog;

    @Schema(description = "部门ID", example = "13920")
    private Long deptId;

    @Schema(description = "部门编码")
    private String deptCode;

    @Schema(description = "内容类型", example = "2")
    private String contentType;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "副标题")
    private String subTitle;

    @Schema(description = "短标题")
    private String shortTitle;

    @Schema(description = "标题样式")
    private String titleStyle;

    @Schema(description = "来源")
    private String source;

    @Schema(description = "来源URL", example = "https://www.qthy.cc")
    private String sourceUrl;

    @Schema(description = "是否原创")
    private String original;

    @Schema(description = "作者")
    private String author;

    @Schema(description = "编辑")
    private String editor;

    @Schema(description = "摘要")
    private String summary;

    @Schema(description = "自定义内容静态化文件路径")
    private String staticPath;

    @Schema(description = "状态", example = "2")
    private String status;

    @Schema(description = "内容属性")
    private Integer attributes;

    @Schema(description = "置顶标识")
    private Long topFlag;

    @Schema(description = "置顶时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] topDate;

    @Schema(description = "排序字段")
    private Long sortFlag;

    @Schema(description = "关键词")
    private String keywords;

    @Schema(description = "TAGs")
    private String tags;

    @Schema(description = "复制类型", example = "2")
    private Integer copyType;

    @Schema(description = "复制源ID", example = "24899")
    private Long copyId;

    @Schema(description = "发布时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] publishDate;

    @Schema(description = "下线时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] offlineDate;

    @Schema(description = "发布通道")
    private String publishPipe;

    @Schema(description = "发布通道属性，配置独立模板用")
    private String publishPipeProps;

    @Schema(description = "链接标志")
    private Boolean linkFlag;

    @Schema(description = "跳转链接", example = "https://www.qthy.cc")
    private String redirectUrl;

    @Schema(description = "是否锁定")
    private String isLock;

    @Schema(description = "锁定用户名")
    private String lockUser;

    @Schema(description = "扩展属性")
    private String configProps;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

    @Schema(description = "备注", example = "你说的对")
    private String remark;

    @Schema(description = "喜欢数", example = "10696")
    private Long likeCount;

    @Schema(description = "评论数", example = "22658")
    private Long commentCount;

    @Schema(description = "收藏数", example = "20255")
    private Long favoriteCount;

    @Schema(description = "浏览量", example = "784")
    private Long viewCount;

    @Schema(description = "贡献ID", example = "23169")
    private Long contributorId;

    @Schema(description = "SEO标题")
    private String seoTitle;

    @Schema(description = "SEO关键词")
    private String seoKeywords;

    @Schema(description = "SEO描述", example = "你说的对")
    private String seoDescription;

    @Schema(description = "属性1")
    private String prop1;

    @Schema(description = "属性2")
    private String prop2;

    @Schema(description = "属性3")
    private String prop3;

    @Schema(description = "属性4")
    private String prop4;

    @Schema(description = "图集")
    private String images;

}