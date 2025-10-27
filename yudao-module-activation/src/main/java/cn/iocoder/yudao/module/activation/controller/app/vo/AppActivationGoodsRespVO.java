package cn.iocoder.yudao.module.activation.controller.app.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "用户APP - 激活码关联商品 Response VO")
@Data
public class AppActivationGoodsRespVO {

    @Schema(description = "索引", requiredMode = Schema.RequiredMode.REQUIRED, example = "26401")
    private Long id;

    @Schema(description = "商品名", requiredMode = Schema.RequiredMode.REQUIRED, example = "李四")
    private String name;

    @Schema(description = "商品描述", requiredMode = Schema.RequiredMode.REQUIRED, example = "你说的对")
    private String description;

    @Schema(description = "商品图标")
    private String icon;

    @Schema(description = "商品其他信息")
    private String info;
}
