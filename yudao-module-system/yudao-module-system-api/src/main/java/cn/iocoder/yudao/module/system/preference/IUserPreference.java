package cn.iocoder.yudao.module.system.preference;

import org.apache.commons.lang3.StringUtils;

/**
 * @author Lilia
 * @Description 用户偏好 配置项
 * @date 2025/3/8 09:42
 **/
public interface IUserPreference {

    /**
     * 唯一标识
     */
    String getId();

    /**
     * 显示名称
     */
    String getName();

    /**
     * 校验数据
     */
    default boolean validate(Object config) {
        return true;
    }


    /**
     * 默认值
     */
    default Object getDefaultValue() {
        return StringUtils.EMPTY;
    }
}
