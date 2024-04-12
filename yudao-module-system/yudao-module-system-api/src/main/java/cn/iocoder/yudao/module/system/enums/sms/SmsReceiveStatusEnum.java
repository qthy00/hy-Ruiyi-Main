package cn.iocoder.yudao.module.system.enums.sms;

import lombok.AllArgsConstructor;
import lombok.Getter;


/**
 * @author 好游-叶福东
 * @date 2024年04月12日 13:30
 *
 *  代码说明：
 *      1.短信的接收状态枚举
 *      2.
 */


@Getter
@AllArgsConstructor
public enum SmsReceiveStatusEnum {

    INIT(0), // 初始化
    SUCCESS(10), // 接收成功
    FAILURE(20), // 接收失败
    ;

    private final int status;

}
