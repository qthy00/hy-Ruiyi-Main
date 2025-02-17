package cn.iocoder.yudao.module.system.fixed;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/17 23:35
 **/
@Getter
@Setter
@AllArgsConstructor
public class FixedConfig {
    public static final String BEAN_PREFIX = "FIXED_CONFIG.";

    /**
     * 固定配置参数键名
     */
    private String key;

    /**
     * 固定配置参数名称
     */
    private String name;

    /**
     * 默认值
     */
    private String defaultValue;

    /**
     * 备注
     */
    private String remark;
}
