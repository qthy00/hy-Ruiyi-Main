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
 * @Description 静态化文件名后缀
 * @date 2025/2/16 16:29
 **/
@Component(FixedDictType.BEAN_PREFIX + StaticSuffix.TYPE)
public class StaticSuffix extends FixedDictType {

    public static final String TYPE = "cms_statics_suffix";

    public static final String SHTML = "shtml";

    public static final String HTML = "html";

    public static final String XML = "xml";

    public static final String JSON = "json";

    private static final DictDataApi dictDataApi = SpringUtils.getBean(DictDataApi.class);


    public StaticSuffix() {
        super(TYPE, "静态文件类型");
        super.addDictData(SHTML, SHTML, 1);
        super.addDictData(HTML, HTML, 2);
        super.addDictData(XML, XML, 3);
        super.addDictData(JSON, JSON, 4);
    }

    public static <T> void decode(List<T> list, Function<T, String> getter, BiConsumer<T, String> setter) {
        dictDataApi.decode(TYPE, list, getter, setter);
    }



}
