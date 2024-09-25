package cn.iocoder.yudao.module.system.enums.permission;

import lombok.AllArgsConstructor;
import lombok.Getter;


/**
 * @author 好游-叶福东
 * @date 2024年04月12日 13:33
 *
 *  代码说明：
 *      1.菜单类型枚举类
 *      2.
 */

@Getter
@AllArgsConstructor
public enum MenuTypeEnum {

    DIR(1), // 目录
    MENU(2), // 菜单
    BUTTON(3) // 按钮
    ;

    /**
     * 类型
     */
    private final Integer type;

}
