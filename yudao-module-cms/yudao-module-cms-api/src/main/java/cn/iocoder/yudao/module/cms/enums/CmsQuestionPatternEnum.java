package cn.iocoder.yudao.module.cms.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author Lilia
 * @Description cms 基础枚举
 * @date 2024-09-24 9:09
 **/

@Getter
@AllArgsConstructor
public enum CmsQuestionPatternEnum {
    // ==================题库-题型===========================
    SINGLE(0, "单选题"),
    MULTIPLE(1, "多选题"),
    UNDEFINED(2, "不定项"),
    JUDGMENT(3, "判断题"),
    FILL_IN(4, "填空题"),
    SHORT_ANSWER(5, "简答题"),
    CASE(6, "案例题"),
    COMPOUND(7, "论述题"),
    COMPOSITE(8, "复合题"),
    ;

    @EnumValue
    private final Integer code;
    private final String name;

    // 根据 code 返回枚举值
    public static CmsQuestionPatternEnum getName(int code) {
        for (CmsQuestionPatternEnum value : CmsQuestionPatternEnum.values()) {
            if (value.getCode() == code) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown code: " + code);
    }


    public static CmsQuestionPatternEnum fromCode(int code) {
        for (CmsQuestionPatternEnum type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        return null;
    }
}
