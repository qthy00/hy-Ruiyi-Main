package cn.iocoder.yudao.module.cms.enums;

import java.util.Objects;

/**
 * @author Lilia
 * @Description 内容复制方式
 * @date 2025/2/26 20:55
 **/
public class ContentCopyType {

    public static final int NONE = 0;

    /**
     * 独立复制，完整拷贝内容所有信息，拷贝的内容变更与源内容无关，仅仅记录来源
     */
    public static final int Independence = 1;

    /**
     * 映射，仅拷贝基础内容信息，可独立修改基础信息，也就是CmsContent表的数据可独立修改，内容详情也就是扩展表共享自来源不可修改
     */
    public static final int Mapping = 2;

    public static final int Link = 3;

    /**
     * 是否独立复制内容
     *
     * @param v
     * @return
     */
    public static boolean isIndependence(Integer v) {
        return Objects.nonNull(v) && v == Independence;
    }

    /**
     * 是否映射内容
     *
     * @param v
     * @return
     */
    public static boolean isMapping(Integer v) {
        return Objects.nonNull(v) && v == Mapping;
    }

    public static boolean isLink(Integer v) {
        return Objects.nonNull(v) && v == Link;
    }
}

