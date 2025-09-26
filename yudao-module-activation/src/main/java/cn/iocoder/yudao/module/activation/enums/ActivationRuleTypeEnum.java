package cn.iocoder.yudao.module.activation.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author Lilia
 * @Description
 * @date 2024-09-24 10:20
 **/
@Getter
@AllArgsConstructor
public enum ActivationRuleTypeEnum {

    // ==================题库-题目来源===========================
    TOOLS("tools", "工具"),
    DOWNLOAD("download", "下载权限"),
    COUPON("coupon", "代金券"),
    POINT("point", "积分"),
    ;

    @EnumValue
    private final String code;
    private final String name;
}
