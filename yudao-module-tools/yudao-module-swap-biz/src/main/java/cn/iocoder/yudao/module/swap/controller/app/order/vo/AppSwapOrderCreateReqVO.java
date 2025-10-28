package cn.iocoder.yudao.module.swap.controller.app.order.vo;

import cn.iocoder.yudao.framework.common.validation.Mobile;
import cn.iocoder.yudao.module.swap.enums.order.SwapOrderTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/14 16:51
 **/
@Schema(description = "用户 App - 交易订单创建 Request VO")
@Data
public class AppSwapOrderCreateReqVO {

    @Schema(description = "订单类型")
    private SwapOrderTypeEnum type;

    @Schema(description = "用户编号", example = "1024")
    private Long userId;

    @Schema(description = "用户类型")
    private Integer userType;

    @Schema(description = "站点编号", example = "1024")
    private Long siteId;

    @Schema(description = "商品 编号", example = "2048")
    @NotNull(message = "商品 编号不能为空")
    private Long itemId;

    @Schema(description = "用户手机", example = "15601691300")
    @Mobile(message = "用户手机格式不正确")
    private String receiverMobile;

    @Schema(description = "是否使用积分", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
    @NotNull(message = "是否使用积分不能为空")
    private Boolean pointStatus;

    @Schema(description = "购买数量", example = "100")
    private Integer quantity;

    @Schema(description = "备注", example = "这个是我的订单哟")
    private String remark;

}
