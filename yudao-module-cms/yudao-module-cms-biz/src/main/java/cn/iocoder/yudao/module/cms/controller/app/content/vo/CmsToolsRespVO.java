package cn.iocoder.yudao.module.cms.controller.app.content.vo;

import cn.iocoder.yudao.module.cms.controller.admin.words.vo.CmsTagsRespVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/6/30 23:49
 **/
@Data
@Schema(description = "用户 APP - 在线工具库 Response VO")
public class CmsToolsRespVO {

    @Schema(description = "工具ID")
    private Long id;

    @Schema(description = "分类ID")
    private Long categoryId;

    @Schema(description = "分类名")
    private String categoryName;

    @Schema(description = "工具名")
    private String name;

    @Schema(description = "工具编号")
    private Integer series;

    @Schema(description = "版本号")
    private String version;

    @Schema(description = "工具描述")
    private String description;

    @Schema(description = "版本更新说明")
    private String updateDescription;

    @Schema(description = "发布说明")
    private String releaseNotes;

    @Schema(description = "是否为付费工具")
    private Boolean paid;

    @Schema(description = "工具价格，单位使用：分")
    private Integer price;

    @Schema(description = "是否在前端展示价格")
    private Boolean showPrice;

    @Schema(description = "免费试用次数")
    private Integer trialNum;

    @Schema(description = "折扣率")
    private Integer discount;

    @Schema(description = "付费类型")
    private Integer paymentType;

    @Schema(description = "评分")
    private Integer rating;

    @Schema(description = "图标")
    private String icon;

    @Schema(description = "LOGO")
    private String logo;

    @Schema(description = "使用次数")
    private Long usageCount;

    @Schema(description = "本月使用次数")
    private Long monthlyUsage;

    @Schema(description = "TAG")
    private List<CmsTagsRespVO> tags;

    @Schema(description = "收藏数")
    private Long favoriteCount;

    @Schema(description = "浏览数")
    private Long viewCount;

    @Schema(description = "点赞数")
    private Long likeCount;

    @Schema(description = "评论数")
    private Long commentCount;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "最后更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "关联栏目ID")
    private Long relationCategoryId;
}
