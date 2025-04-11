package cn.iocoder.yudao.module.system.enums;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * @author Lilia
 * @Description 字典模块归属枚举
 * @date 2025/4/11 22:11
 **/
@Getter
@AllArgsConstructor
public enum DictModuleEnum implements ArrayValuable<Integer> {

    CMS(1, "是"),
    CRM(2, "否");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(DictModuleEnum::getStatus).toArray(Integer[]::new);

    /**
     * 状态值
     */
    private final Integer status;
    /**
     * 状态名
     */
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }


    public static boolean isEnable(Boolean status) {
        return status;
    }

    public static boolean isDisable(Boolean status) {
        return status;
    }

}
