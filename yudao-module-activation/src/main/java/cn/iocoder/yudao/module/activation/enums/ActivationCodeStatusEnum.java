package cn.iocoder.yudao.module.activation.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author Lilia
 * @Description 激活码状态枚举
 * @date 2024-09-24 10:20
 **/
@Getter
@AllArgsConstructor
public enum ActivationCodeStatusEnum {

    UNISSUED(0, "未发放"),
    ISSUED(1, "已发放给商户"),
    ACTIVATED(2, "已激活"),
    EXPIRED(3, "已过期"),
    INVALID(4, "已作废"),
    ;

    @EnumValue
    private final Integer code;
    private final String name;
}
