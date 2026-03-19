package cn.iocoder.yudao.module.swap.enums.affiliate;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;


/**
 * @author Lilia
 * @Description 分佣模式枚举
 * @date 2025/7/29 04:01
 **/
@AllArgsConstructor
@Getter
public enum AffiliateEnabledConditionEnum implements ArrayValuable<Integer> {

    /**
     * 所有用户都可以分销
     */
    ALL(1, "人人分销"),
    /**
     * 仅可后台手动设置推广员
     */
    ADMIN(2, "指定分销"),
    ;

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(AffiliateEnabledConditionEnum::getCondition).toArray(Integer[]::new);

    /**
     * 模式
     */
    private final Integer condition;
    /**
     * 名字
     */
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

}
