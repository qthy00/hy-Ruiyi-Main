package cn.iocoder.yudao.module.swap.enums.aftersale;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * @author Lilia
 * @Description 售后操作类型的枚举
 * @date 2025/7/23 23:54
 **/
@RequiredArgsConstructor
@Getter
public enum SwapAfterSaleOperateTypeEnum {

    MEMBER_CREATE(10, "会员申请退款"),
    ADMIN_AGREE_APPLY(11, "商家同意退款"),
    ADMIN_DISAGREE_APPLY(12, "商家拒绝退款"),
    ADMIN_REFUND(30, "商家退款"),
    MEMBER_CANCEL(40, "会员取消退款"),
    ;

    /**
     * 操作类型
     */
    private final Integer type;
    /**
     * 操作描述
     */
    private final String content;

}
