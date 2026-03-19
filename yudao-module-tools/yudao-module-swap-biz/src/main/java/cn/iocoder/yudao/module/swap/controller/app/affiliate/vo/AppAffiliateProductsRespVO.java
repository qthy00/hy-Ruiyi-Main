package cn.iocoder.yudao.module.swap.controller.app.affiliate.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "用户 App - 分销商品 Response VO")
@Data
public class AppAffiliateProductsRespVO extends AppAffiliateProductPriceRespVO{

    @Schema(description = "工具ID")
    private Long contentId;

    @Schema(description = "工具编号")
    private Integer series;

    @Schema(description = "工具名称")
    private String name;

    @Schema(description = "工具描述")
    private String description;

    @Schema(description = "图标")
    private String icon;

    @Schema(description = "工具图片")
    private String logo;

    @Schema(description = "海报背景图")
    private String background;

    @Schema(description = "现价")
    private Integer price;

    @Schema(description = "原价")
    private Integer originalPrice;

}
