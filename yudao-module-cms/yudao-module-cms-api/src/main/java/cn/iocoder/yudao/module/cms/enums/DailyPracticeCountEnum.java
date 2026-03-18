package cn.iocoder.yudao.module.cms.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 每日一练题目数量枚举
 *
 * @author Lilia
 */
@Getter
@AllArgsConstructor
public enum DailyPracticeCountEnum {

    FIVE(5, "5题"),
    TEN(10, "10题"),
    FIFTEEN(15, "15题"),
    TWENTY(20, "20题");

    private final Integer count;
    private final String name;

    /**
     * 有效的数量值集合
     */
    public static final Set<Integer> VALID_COUNTS = Arrays.stream(values())
            .map(DailyPracticeCountEnum::getCount)
            .collect(Collectors.toSet());

    /**
     * 每日一练默认生成总数
     */
    public static final int TOTAL_GENERATE_COUNT = 20;

    /**
     * 单选题目标数量
     */
    public static final int SINGLE_CHOICE_TARGET = 16;

    /**
     * 多选题目标数量
     */
    public static final int MULTI_CHOICE_TARGET = 4;

    /**
     * 单选题类型值
     */
    public static final int SINGLE_CHOICE_TYPE = 0;

    /**
     * 多选题类型值
     */
    public static final int MULTI_CHOICE_TYPE = 1;

    /**
     * 判断是否为有效的数量值
     */
    public static boolean isValid(Integer count) {
        return count != null && VALID_COUNTS.contains(count);
    }
}
