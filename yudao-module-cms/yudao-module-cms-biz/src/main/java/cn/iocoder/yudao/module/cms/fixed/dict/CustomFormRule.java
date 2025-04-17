package cn.iocoder.yudao.module.cms.fixed.dict;

import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.module.system.api.dict.DictDataApi;
import cn.iocoder.yudao.module.system.fixed.FixedDictType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * @author Lilia
 * @Description 自定义表单提交限制规则
 * @date 2025/3/16 06:33
 **/
@Component(FixedDictType.BEAN_PREFIX + CustomFormRule.TYPE)
public class CustomFormRule extends FixedDictType {

    public static final String TYPE = "CustomFormRule";

    public static final String Unlimited = "0"; // 无限制

    //public static final String IP = "1"; // IP
    //
    //public static final String BrowserFingerprint = "2"; // 浏览器指纹


    private static final DictDataApi dictDataApi = SpringUtils.getBean(DictDataApi.class);

    public CustomFormRule() {
        super(TYPE, "自定义表单限制状态");
        super.addDictData("无限制", Unlimited, 1);
        //super.addDictData("IP", IP, 2);
        //super.addDictData("浏览器指纹", BrowserFingerprint, 3);
    }

    public static <T> void decode(List<T> list, Function<T, String> getter, BiConsumer<T, String> setter) {
        dictDataApi.decode(TYPE, list, getter, setter);
    }
}
