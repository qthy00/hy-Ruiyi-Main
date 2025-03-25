package cn.iocoder.yudao.module.cms.service.model;

import java.util.Objects;
import org.apache.commons.lang3.StringUtils;

/**
 * @author Lilia
 * @Description 元数据模型字段控件类型
 * @date 2025/2/22 23:27
 **/
public interface IMetaControlType {

    String BEAN_PREFIX = "MetaControlType_";

    /**
     * 类型
     */
    String getType();

    /**
     * 名称
     */
    String getName();

    /**
     * 展示转存储
     */
    default String valueAsString(Object obj) {
        return Objects.isNull(obj) ? StringUtils.EMPTY : obj.toString();
    }

    /**
     * 存储转展示
     */
    default Object stringAsValue(String valueStr) {
        return valueStr;
    }
}
