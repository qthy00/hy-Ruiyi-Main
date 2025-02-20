package cn.iocoder.yudao.module.staticize.tag;

import cn.iocoder.yudao.module.staticize.enums.TagAttrDataType;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/20 00:26
 **/
@Data
public class TagAttr {
    /**
     * 标签属性名：page = 是否分页获取数据
     */
    public final static String AttrName_Page = "page";

    /**
     * 标签属性名：size = 每页数据量
     *
     * <p>
     * page=true时作为全局分页参数
     * page=false时作为标签数据列表上限值
     * </p>
     */
    public final static String AttrName_PageSize = "size";

    /**
     * 标签属性名：condition = 扩展条件
     */
    public final static String AttrName_Condition = "condition";

    /**
     * 属性名称
     */
    private String name;

    /**
     * 是否必填
     */
    private boolean mandatory;

    /**
     * 用法说明
     */
    private String usage;

    /**
     * 属性数据类型
     */
    private TagAttrDataType dataType;

    /**
     * 属性可选项
     */
    private List<TagAttrOption> options;

    /**
     * 属性默认值
     */
    private String defaultValue;

    /**
     * 布尔值可选项
     */
    public static List<TagAttrOption> BOOL_OPTIONS = List.of(
            new TagAttrOption("true", "Yes"),
            new TagAttrOption("false", "No")
    );

    public TagAttr(String name, boolean mandatory, TagAttrDataType dataType, String usage) {
        this.name = name;
        this.mandatory = mandatory;
        this.dataType = dataType;
        this.usage = usage;
        if (dataType == TagAttrDataType.BOOLEAN) {
            this.setOptions(BOOL_OPTIONS);
        }
    }

    public TagAttr(String name, boolean mandatory, TagAttrDataType dataType, String usage, List<TagAttrOption> options) {
        this.name = name;
        this.mandatory = mandatory;
        this.dataType = dataType;
        this.usage = usage;
        this.options = options;
    }

    public TagAttr(String name, boolean mandatory, TagAttrDataType dataType, String usage, String defaultValue) {
        this.name = name;
        this.mandatory = mandatory;
        this.dataType = dataType;
        this.usage = usage;
        this.defaultValue = defaultValue;
        if (dataType == TagAttrDataType.BOOLEAN) {
            this.setOptions(BOOL_OPTIONS);
        }
    }

    public TagAttr(String name, boolean mandatory, TagAttrDataType dataType, String usage, List<TagAttrOption> options, String defaultValue) {
        this.name = name;
        this.mandatory = mandatory;
        this.dataType = dataType;
        this.usage = usage;
        this.options = options;
        this.defaultValue = defaultValue;
    }
}
