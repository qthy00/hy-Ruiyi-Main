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
@Component(FixedDictType.BEAN_PREFIX + QuestionType.TYPE)
public class QuestionType extends FixedDictType {

    public static final String TYPE = "cms_question_type";

    public static final String SINGLE = "0";
    public static final String MULTIPLE = "1";
    public static final String UNDEFINED = "2";
    public static final String JUDGMENT = "3";
    public static final String FILL_IN = "4";
    public static final String SHORT_ANSWER = "5";
    public static final String CASE = "6";
    public static final String COMPOUND = "7";
    public static final String COMPOSITE = "8";

    private static final Map<String, String> LABEL_MAP = new HashMap<>();
    static {
        LABEL_MAP.put(SINGLE, "单选题");
        LABEL_MAP.put(MULTIPLE, "多选题");
        LABEL_MAP.put(UNDEFINED, "不定项");
        LABEL_MAP.put(JUDGMENT, "判断题");
        LABEL_MAP.put(FILL_IN, "填空题");
        LABEL_MAP.put(SHORT_ANSWER, "简答题");
        LABEL_MAP.put(CASE, "案例题");
        LABEL_MAP.put(COMPOUND, "论述题");
        LABEL_MAP.put(COMPOSITE, "复合题");
    }

    private static final DictDataApi dictDataApi = SpringUtils.getBean(DictDataApi.class);

    public QuestionType() {
        super(TYPE, "题目类型");
        LABEL_MAP.forEach((value, label) -> super.addDictData(label, value, Integer.parseInt(value) + 1));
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

