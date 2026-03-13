package cn.iocoder.yudao.module.swap.enums.order;

import cn.hutool.core.util.ObjectUtil;
import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

/**
 * @author Lilia
 * @Description 交易订单 - 类型
 * @date 2025/10/22 23:49
 **/
@RequiredArgsConstructor
@Getter
public enum SwapOrderTypeEnum implements ArrayValuable<Integer> {

    TOOLS(0, "工具订单"),
    ACTIVATION(1, "激活码订单"),
    ACTIVATION_DEPOSIT(2, "激活码押金订单"),
    QUESTION_BANK(3, "题库订单"),
    ;

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(SwapOrderTypeEnum::getType).toArray(Integer[]::new);

    /**
     * 类型
     */
    private final Integer type;
    /**
     * 类型名
     */
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

    public static boolean isTools(Integer type) {
        return ObjectUtil.equal(type, TOOLS.getType());
    }

    public static boolean isActivation(Integer type) {
        return ObjectUtil.equal(type, ACTIVATION.getType());
    }

    public static boolean isActivationDeposit(Integer type) {
        return ObjectUtil.equal(type, ACTIVATION_DEPOSIT.getType());
    }

    public static boolean isQuestionBank(Integer type) {
        return ObjectUtil.equal(type, QUESTION_BANK.getType());
    }



}
