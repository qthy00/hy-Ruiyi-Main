package cn.iocoder.yudao.module.staticize.tag;

import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/20 00:27
 **/
@Data
public class TagAttrOption {
    /**
     * 标签属性可选项值
     */
    String value;

    /**
     * 标签属性可选项描述
     */
    String desc;

    public TagAttrOption(String value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    public String lowerCaseValue() {
        return this.value.toLowerCase();
    }
}
