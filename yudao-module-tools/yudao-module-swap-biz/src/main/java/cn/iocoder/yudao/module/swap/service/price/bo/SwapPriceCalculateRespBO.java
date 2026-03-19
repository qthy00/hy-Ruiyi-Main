package cn.iocoder.yudao.module.swap.service.price.bo;

import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/14 17:57
 **/
@Data
public class SwapPriceCalculateRespBO {

    /**
     * 订单类型
     */
    private Integer type;

    /**
     * 商品编号
     */
    private Long itemId;

    /**
     * 商品名
     */
    private String itemName;
    /**
     * 商品名
     */
    private String itemDescription;
    /**
     * 商品图片
     */
    private String itemLogo;
    /**
     * 商品数量
     */
    private Integer quantity;

    /**
     * 会员剩余积分
     */
    private Integer totalPoint;
    /**
     * 使用的积分
     */
    private Integer usePoint;
    /**
     * 赠送的积分
     */
    private Integer givePoint;

    /**
     * 商品原价（总），单位：分
     * <p>
     * 对应 taobao 的 trade.total_fee 字段
     */
    private Integer totalPrice;
    /**
     * 订单优惠（总），单位：分
     * <p>
     * 对应 taobao 的 order.discount_fee 字段
     */
    private Integer discountPrice;
    /**
     * 积分抵扣的金额，单位：分
     * <p>
     * 对应 taobao 的 trade.point_fee 字段
     */
    private Integer pointPrice;
    /**
     * VIP 减免金额，单位：分
     */
    private Integer vipPrice;
    /**
     * 最终购买金额（总），单位：分
     * <p>
     * = {@link #totalPrice}
     * - {@link #pointPrice}
     * - {@link #discountPrice}
     * - {@link #vipPrice}
     */
    private Integer payPrice;


}
