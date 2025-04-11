package cn.iocoder.yudao.module.cms.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author Lilia
 * @Description Cms字典状态枚举
 * @date 2025/4/11 22:11
 **/
@Getter
@AllArgsConstructor
public enum CmsDictStatusEnum {

    YES(true, "是"),
    NO(false, "否");

    /**
     * 状态值
     */
    private final Boolean status;
    /**
     * 状态名
     */
    private final String name;


    public static boolean isEnable(Boolean status) {
        return status;
    }

    public static boolean isDisable(Boolean status) {
        return status;
    }

}
