package cn.iocoder.yudao.module.system.enums;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author Lilia
 * @Description 字典模块归属枚举
 * @date 2025/4/11 22:11
 **/
@Getter
@AllArgsConstructor
public enum DictModuleEnum implements ArrayValuable<Integer> {

    CMS(1, "CMS模块"),
    CRM(2, "CRM模块");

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


    public static boolean isCMS(Integer status) {
        return Objects.equals(status, CMS.getStatus());
    }

    public static boolean isCRM(Integer status) {
        return Objects.equals(status, CRM.getStatus());
    }

}
