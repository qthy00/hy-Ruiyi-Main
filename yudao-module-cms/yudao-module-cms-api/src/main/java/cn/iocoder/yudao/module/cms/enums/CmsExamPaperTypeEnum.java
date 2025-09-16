package cn.iocoder.yudao.module.cms.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author Lilia
 * @Description  试卷类型枚举
 * @date 2025/9/10 13:35
 **/
@Getter
@AllArgsConstructor
public enum CmsExamPaperTypeEnum {

    MOCK(1, "模拟卷"),
    EXAM(2, "真题卷"),
    PRACTICE(3, "练习卷");

    @EnumValue
    private final Integer code;
    private final String name;
}
