package cn.iocoder.yudao.module.cms.fixed;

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
 * @Description 扩展模型扩展数据类型
 * @date 2025/2/25 13:38
 **/
@Component(FixedDictType.BEAN_PREFIX + ModelDataType.TYPE)
public class ModelDataType extends FixedDictType {

    public static final String TYPE = "cms_model_data_type";

    public static final String SITE = "site"; // 站点

    public static final String CATALOG = "catalog"; // 栏目

    public static final String CONTENT = "content"; // 内容

    private static final DictDataApi dictDataApi = SpringUtils.getBean(DictDataApi.class);


    public ModelDataType() {
        super(TYPE, "扩展模型数据类型");
        super.addDictData("站点", SITE, 1);
        super.addDictData("栏目", CATALOG, 2);
        super.addDictData("内容", CONTENT, 3);
    }

    public static <T> void decode(List<T> list, Function<T, String> getter, BiConsumer<T, String> setter) {
        dictDataApi.decode(TYPE, list, getter, setter);
    }
}
