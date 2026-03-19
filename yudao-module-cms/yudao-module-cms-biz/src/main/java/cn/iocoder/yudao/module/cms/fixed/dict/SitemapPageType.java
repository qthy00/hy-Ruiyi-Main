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
 * @Description Sitemap页面类型
 * @date 2025/3/8 02:50
 **/
@Component(FixedDictType.BEAN_PREFIX + SitemapPageType.TYPE)
public class SitemapPageType extends FixedDictType {

    public static final String TYPE = "cms_sitemap_page_type";

    public static final String PC = "pc";

    public static final String Mobile = "mobile";

    public static final String PC_Mobile = "pc,mobile";

    private static final DictDataApi dictDataApi = SpringUtils.getBean(DictDataApi.class);

    public SitemapPageType() {
        super(TYPE, "发布通道页面类型");
        super.addDictData("PC端", PC, 1);
        super.addDictData("移动端", Mobile, 2);
        super.addDictData("自适应", PC_Mobile, 3);
    }

    public static <T> void decode(List<T> list, Function<T, String> getter, BiConsumer<T, String> setter) {
        dictDataApi.decode(TYPE, list, getter, setter);
    }
}
