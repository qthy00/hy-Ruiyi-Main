package cn.iocoder.yudao.module.swap.enums.affiliate;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * @author Lilia
 * @Description 佣金记录状态枚举
 * @date 2025/7/29 05:07
 **/
@AllArgsConstructor
@Getter
public enum AffiliateRecordStatusEnum implements ArrayValuable<Integer> {

    WAIT_SETTLEMENT(0, "待结算"),
    SETTLEMENT(1, "已结算"),
    CANCEL(2, "已取消"),
    ;

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(AffiliateRecordStatusEnum::getStatus).toArray(Integer[]::new);

    /**
     * 状态
     */
    private final Integer status;
    /**
     * 名字
     */
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

}
