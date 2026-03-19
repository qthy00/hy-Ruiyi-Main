package cn.iocoder.yudao.module.system.fixed.dict;

import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.module.system.api.dict.DictDataApi;
import cn.iocoder.yudao.module.system.fixed.FixedDictType;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/16 22:00
 **/
@Component(FixedDictType.BEAN_PREFIX + YesOrNo.TYPE)
public class YesOrNo extends FixedDictType {

    public static final String TYPE = "infra_boolean_string";

    public static final Boolean YES = true;

    public static final Boolean NO = false;

    @Resource
    private DictDataApi dictDataApi;


    public YesOrNo() {
        super(TYPE, "Boolean 是否类型");
        super.addDictData("是", "true", 1);
        super.addDictData("否", "false", 2);
    }

    public static boolean isYes(Boolean v) {
        return YES.equals(v);
    }

    public static boolean isNo(Boolean v) {
        return !isYes(v);
    }

    public <T> void decode(List<T> list, Function<T, String> getter, BiConsumer<T, String> setter) {
        dictDataApi.decode(TYPE, list, getter, setter);
    }
}
