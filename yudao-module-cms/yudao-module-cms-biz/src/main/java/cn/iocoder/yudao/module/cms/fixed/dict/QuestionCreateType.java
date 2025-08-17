package cn.iocoder.yudao.module.cms.fixed.dict;

import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.module.system.api.dict.DictDataApi;
import cn.iocoder.yudao.module.system.enums.DictModuleEnum;
import cn.iocoder.yudao.module.system.fixed.FixedDictType;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

import static cn.iocoder.yudao.framework.common.util.servlet.ServletUtils.getCurrentSite;

/**
 * @author Lilia
 * @Description  题目类型
 * @date 2025/3/4 06:29
 **/
@Component(FixedDictType.BEAN_PREFIX + QuestionCreateType.TYPE)
public class QuestionCreateType extends FixedDictType {

    public static final String TYPE = "cms_question_create_type";

    public static final String UNCERTAIN = "0";
    public static final String SPIDER = "1";
    public static final String AI = "2";
    public static final String HISTORY = "3";
    public static final String CHAPTER = "4";
    public static final String USER_UPLOADER = "5";
    public static final String ABANDON = "6";

    private static final DictDataApi dictDataApi = SpringUtils.getBean(DictDataApi.class);

    private static final Map<String, String> LABEL_MAP = new HashMap<>();

    static {
        LABEL_MAP.put(UNCERTAIN, "未分类");
        LABEL_MAP.put(SPIDER, "采集题");
        LABEL_MAP.put(AI, "AI出题");
        LABEL_MAP.put(HISTORY, "历年真题");
        LABEL_MAP.put(CHAPTER, "章节题");
        LABEL_MAP.put(USER_UPLOADER, "用户上传");
        LABEL_MAP.put(ABANDON, "废弃题");
    }

    public QuestionCreateType() {
        super(TYPE, "创作类型");
        LABEL_MAP.forEach((value, label) -> super.addDictData(label, value, Integer.parseInt(value)));
    }


    public static <T> void decode(List<T> list, Function<T, String> getter, BiConsumer<T, String> setter) {
        dictDataApi.decode(TYPE, list, getter, setter);
    }


    public static String getLabel(Integer value) {
        String label = LABEL_MAP.getOrDefault(value.toString(), "未知类型");
        if ("未知类型".equals(label)) {
            label = dictDataApi.getDictDataLabel(TYPE, String.valueOf(value), DictModuleEnum.CMS, getCurrentSite());
        }
        return label;
    }
}

