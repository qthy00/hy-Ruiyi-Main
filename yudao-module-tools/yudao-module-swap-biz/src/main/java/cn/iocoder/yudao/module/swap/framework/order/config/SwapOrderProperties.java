package cn.iocoder.yudao.module.swap.framework.order.config;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/15 09:42
 **/
@ConfigurationProperties(prefix = "qthy.swap.order")
@Data
@Validated
public class SwapOrderProperties {

    private static final String PAY_APP_KEY_DEFAULT = "swap";

    /**
     * 支付应用标识
     *
     * 在 pay 模块的 [支付管理 -> 应用信息] 里添加
     */
    @NotEmpty(message = "Pay 应用标识不能为空")
    private String payAppKey = PAY_APP_KEY_DEFAULT;

    /**
     * 支付超时时间
     */
    @NotNull(message = "支付超时时间不能为空")
    private Duration payExpireTime;
}
