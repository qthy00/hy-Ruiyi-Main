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
 * @Description 自定义表单状态
 * @date 2025/3/16 06:31
 **/
@Component(FixedDictType.BEAN_PREFIX + CustomFormStatus.TYPE)
public class CustomFormStatus extends FixedDictType {

    public static final String TYPE = "cms_custom_form_status";

    public static final int DRAFT = 0; // 草稿

    public static final int PUBLISHED = 10; // 已发布

    public static final int OFFLINE = 20; // 已下线

    private static final DictDataApi dictDataApi = SpringUtils.getBean(DictDataApi.class);

    public CustomFormStatus() {
        super(TYPE, "自定义表单状态");
        super.addDictData("草稿", String.valueOf(DRAFT), 1);
        super.addDictData("已发布", String.valueOf(PUBLISHED), 2);
        super.addDictData("已下线", String.valueOf(OFFLINE), 3);
    }

    public static <T> void decode(List<T> list, Function<T, String> getter, BiConsumer<T, String> setter) {
        dictDataApi.decode(TYPE, list, getter, setter);
    }
}
