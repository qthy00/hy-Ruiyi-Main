package cn.iocoder.yudao.module.cms.fixed.dict;

import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.module.system.api.dict.DictDataApi;
import cn.iocoder.yudao.module.system.fixed.FixedDictType;
import org.checkerframework.checker.units.qual.N;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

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


    private static final DictDataApi dictDataApi = SpringUtils.getBean(DictDataApi.class);

    public QuestionType() {
        super(TYPE, "题目类型");
        super.addDictData("单选题", SINGLE, 1);
        super.addDictData("多选题", MULTIPLE, 2);
        super.addDictData("不定项", UNDEFINED, 3);
        super.addDictData("判断题", JUDGMENT, 4);
        super.addDictData("填空题", FILL_IN, 5);
        super.addDictData("简答题", SHORT_ANSWER, 6);
        super.addDictData("案例题", CASE, 7);
        super.addDictData("论述题", COMPOUND, 8);
        super.addDictData("复合题", COMPOSITE, 9);
    }

    public static <T> void decode(List<T> list, Function<T, String> getter, BiConsumer<T, String> setter) {
        dictDataApi.decode(TYPE, list, getter, setter);
    }


    public static String getLabel(String value) {
        return dictDataApi.getDictDataLabel(TYPE, Integer.valueOf(value));
    }
}

