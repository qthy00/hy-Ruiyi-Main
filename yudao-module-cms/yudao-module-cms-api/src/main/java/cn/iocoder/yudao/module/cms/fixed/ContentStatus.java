package cn.iocoder.yudao.module.cms.fixed;

import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.module.system.api.dict.DictDataApi;
import cn.iocoder.yudao.module.system.fixed.FixedDictType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * @author Lilia
 * @Description 内容状态
 * @date 2025/3/3 10:16
 **/
@Component(FixedDictType.BEAN_PREFIX + ContentStatus.TYPE)
public class ContentStatus extends FixedDictType {

    public static final String TYPE = "cms_content_status";

    public static final String DRAFT = "0"; // 初稿

    public static final String TO_PUBLISHED = "20"; // 待发布

    public static final String PUBLISHED = "30"; // 已发布

    public static final String OFFLINE = "40"; // 已下线

    public static final String EDITING = "60"; // 重新编辑

    private static final DictDataApi dictTypeService = SpringUtils.getBean(DictDataApi.class);

    public ContentStatus() {
        super(TYPE, "内容状态");
        super.addDictData("初稿", DRAFT, 1);
        super.addDictData("待发布", TO_PUBLISHED, 2);
        super.addDictData("已发布", PUBLISHED, 3);
        super.addDictData("已下线", OFFLINE, 4);
        super.addDictData("重新编辑", EDITING, 5);
    }

    public static boolean isDraft(String status) {
        return DRAFT.equals(status);
    }

    public static boolean isPublished(String v) {
        return PUBLISHED.equals(v);
    }

    public static boolean isToPublish(String v) {
        return TO_PUBLISHED.equals(v);
    }

    public static boolean isToPublishOrPublished(String v) {
        return PUBLISHED.equals(v) || TO_PUBLISHED.equals(v);
    }

    public static boolean isOffline(String v) {
        return OFFLINE.equals(v);
    }

    public static boolean isEditing(String v) {
        return EDITING.equals(v);
    }

    public static boolean canDelete(String v) {
        return !PUBLISHED.equals(v);
    }


    public static <T> void decode(List<T> list, Function<T, String> getter, BiConsumer<T, String> setter) {
        dictTypeService.decode(TYPE, list, getter, setter);
    }

    public static List<String> all() {
        return List.of(DRAFT, TO_PUBLISHED, PUBLISHED, OFFLINE, EDITING);
    }
}
