package cn.iocoder.yudao.module.cms.fixed;

import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.module.system.api.dict.DictDataApi;
import cn.iocoder.yudao.module.system.fixed.FixedDictType;
import jakarta.annotation.Resource;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * @author Lilia
 * @Description 页面部件状态
 * @date 2025/2/26 16:00
 **/
@Component(FixedDictType.BEAN_PREFIX + PageWidgetStatus.TYPE)
public class PageWidgetStatus extends FixedDictType {

    public static final String TYPE = "cms_page_widget_status";

    public static final String DRAFT = "0"; // 初稿

    public static final String PUBLISHED = "30"; // 已发布

    public static final String OFFLINE = "40"; // 已下线

    public static final String EDITING = "60"; // 重新编辑

    private static final DictDataApi dictDataApi = SpringUtils.getBean(DictDataApi.class);


    public PageWidgetStatus() {
        super(TYPE, "CMS内容状态");
        super.addDictData("初稿", DRAFT, 1);
        super.addDictData("已发布", PUBLISHED, 2);
        super.addDictData("已下线", OFFLINE, 3);
        super.addDictData("重新编辑", EDITING, 4);
    }

    public static boolean isPublished(String v) {
        return PUBLISHED.equals(v);
    }

    public static <T> void decode(List<T> list, Function<T, String> getter, BiConsumer<T, String> setter) {
        dictDataApi.decode(TYPE, list, getter, setter);
    }

}
