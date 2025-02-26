package cn.iocoder.yudao.module.search.fixed;

import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.module.system.api.dict.DictDataApi;
import cn.iocoder.yudao.module.system.fixed.FixedDictType;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description 分词方式
 * @date 2025/2/24 23:34
 **/
@Component(FixedDictType.BEAN_PREFIX + WordAnalyzeType.TYPE)
public class WordAnalyzeType extends FixedDictType {

    public static final String TYPE = "cms_word_analyze_type";

    public static final String IKSmart = "ik_smart";

    public static final String IKMaxWord = "ik_max_word";

    @Resource
    private DictDataApi dictDataApi;

    public WordAnalyzeType() {
        super(TYPE, "索引分词方式");
        super.addDictData("最少切分", IKSmart, 1);
        super.addDictData("最细粒度划分", IKMaxWord, 2);
    }
}
