package cn.iocoder.yudao.module.swap.enums.order;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/18 11:30
 **/
@RequiredArgsConstructor
@Getter
public enum PaymentTypeEnum {
    BUYOUT(1, "永久买断"),
    SUBSCRIPTION(2, "按月订阅"),
    PER_USE(3, "按次购买");

    private final int code;
    private final String description;
}
