package cn.iocoder.yudao.module.spider.enums;

import lombok.Getter;

/**
 * @author Lilia
 * @Description
 * @date 2024-10-05 11:55
 **/
@Getter
public enum HandleResultOption {
    HANDLE_HTML_TAG(1),
    REPLACE_CONTENT(2),
    TRANSFER_DATA(3),
    HANDLE_IMAGE(4),
    PREFIX_OR_SUFFIX(5),
    HANDLE_INSERT(6),
    CHAR_LENGTH(7),
    FILL_VALUE(8),
    SUMMARY_LENGTH(9),
    SEPARATE_WORDS(10);

    // 获取枚举的数字值
    // 枚举的数字字段
    private final int value;

    // 构造函数，将数字与枚举值关联
    HandleResultOption(int value) {
        this.value = value;
    }

    // 根据数字查找对应的枚举
    public static HandleResultOption fromValue(int value) {
        // 遍历枚举值，匹配传入的数字
        for (HandleResultOption option : HandleResultOption.values()) {
            if (option.getValue() == value) {
                return option;
            }
        }
        // 如果未找到匹配项，抛出异常或返回 null
        throw new IllegalArgumentException("Invalid value: " + value);
    }
}
