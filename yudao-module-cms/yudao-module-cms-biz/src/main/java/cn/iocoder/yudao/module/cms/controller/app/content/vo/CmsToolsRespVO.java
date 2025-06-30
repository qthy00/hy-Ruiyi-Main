package cn.iocoder.yudao.module.cms.controller.app.content.vo;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentApiVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/6/30 23:49
 **/
@Data
@Schema(description = "用户 APP - 在线工具库 Response VO")
public class CmsToolsRespVO extends ContentApiVO {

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

    @Schema(description = "使用次数")
    private Integer usage_count;

}
