package cn.iocoder.yudao.module.system.enums.notice;

import lombok.AllArgsConstructor;
import lombok.Getter;


/**
 * @author 好游-叶福东
 * @date 2024年04月12日 13:35
 *
 *  代码说明：
 *      1.通知类型
 *      2.
 */


@Getter
@AllArgsConstructor
public enum NoticeTypeEnum {

    NOTICE(1),
    ANNOUNCEMENT(2);

    /**
     * 类型
     */
    private final Integer type;

}
