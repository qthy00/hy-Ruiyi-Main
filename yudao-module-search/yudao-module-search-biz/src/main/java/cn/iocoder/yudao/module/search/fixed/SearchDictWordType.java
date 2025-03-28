package cn.iocoder.yudao.module.search.fixed;

import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.module.system.api.dict.DictDataApi;
import cn.iocoder.yudao.module.system.fixed.FixedDictType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * @author Lilia
 * @Description 分词库自定义词类型
 * @date 2025/3/18 14:03
 **/
@Component(FixedDictType.BEAN_PREFIX + SearchDictWordType.TYPE)
public class SearchDictWordType extends FixedDictType {

    public static final String TYPE = "SearchDictWordType";

    public static final String WORD = "WORD";

    public static final String STOP = "STOP";

    private static final DictDataApi dictDataApi = SpringUtils.getBean(DictDataApi.class);


    public SearchDictWordType() {
        super(TYPE, "自定义词库类型");
        super.addDictData("扩展词", WORD, 1);
        super.addDictData("停止词", STOP, 2);
    }

    public static <T> void decode(List<T> list, Function<T, String> getter, BiConsumer<T, String> setter) {
        dictDataApi.decode(TYPE, list, getter, setter);
    }
}
