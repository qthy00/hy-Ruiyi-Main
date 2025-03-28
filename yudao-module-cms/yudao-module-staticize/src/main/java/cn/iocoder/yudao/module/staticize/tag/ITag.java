package cn.iocoder.yudao.module.staticize.tag;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/20 00:25
 **/
public interface ITag {

    /**
     * 标签名
     *
     * <@value></@value>
     */
    String getTagName();

    /**
     * 标签名称
     */
    String getName();

    /**
     * 标签描述
     */
    default String getDescription() {
        return "";
    }

    /**
     * 标签属性定义
     */
    default List<TagAttr> getTagAttrs() {
        return List.of();
    }

    default Class<?> getDataClass() {
        return null;
    }
}
