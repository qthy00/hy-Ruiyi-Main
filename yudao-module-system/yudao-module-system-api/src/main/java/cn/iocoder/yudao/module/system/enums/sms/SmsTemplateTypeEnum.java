package cn.iocoder.yudao.module.system.enums.sms;

import lombok.AllArgsConstructor;
import lombok.Getter;



/**
 * @author 好游-叶福东
 * @date 2024年04月12日 13:28
 *
 *  代码说明：
 *      1.短信的模板类型枚举
 *      2.
 */

@Getter
@AllArgsConstructor
public enum SmsTemplateTypeEnum {

    VERIFICATION_CODE(1), // 验证码
    NOTICE(2), // 通知
    PROMOTION(3), // 营销
    ;

    /**
     * 类型
     */
    private final int type;

}
