package cn.iocoder.yudao.module.cms.utils;

import cn.iocoder.yudao.module.cms.enums.CmsQuestionPatternEnum;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/9 23:17
 **/
public class CmsQuestionPatternUtil {
    // 自定义映射：key 为标准题型名称（与枚举中的 name 保持一致），value 为该题型的所有别名
    private static final Map<String, List<String>> CUSTOM_MAP = new HashMap<>();

    static {
        CUSTOM_MAP.put("单选题", Arrays.asList("最佳选择题", "共用题干单选题", "共用备选答案单选题", "单选题"));
        CUSTOM_MAP.put("多选题", Arrays.asList("多项选择题", "多选题"));
        CUSTOM_MAP.put("不定项", Arrays.asList("不定项", "不定项选择题"));
        CUSTOM_MAP.put("判断题", List.of("判断题"));
        CUSTOM_MAP.put("填空题", List.of("填空题"));
        CUSTOM_MAP.put("简答题", Arrays.asList("简答题", "问答题", "应用题", "计算题"));
        CUSTOM_MAP.put("案例题", Arrays.asList("分析题", "案例题"));
        CUSTOM_MAP.put("论述题", List.of("论述题"));
        CUSTOM_MAP.put("复合题", List.of("复合题"));
    }

    /**
     * 根据用户传入的题型别名返回对应的枚举 code
     *
     * @param inputName 用户输入的题型名称（例如："多项选择题"）
     * @return 对应的 CmsQuestionPatternEnum 中的 code
     * @throws IllegalArgumentException 如果未匹配到对应的题型
     */
    public static Integer getCodeByPatternName(String inputName) {
        if(inputName == null || inputName.isEmpty()) {
            return 0;
        }
        // 遍历自定义映射
        for (Map.Entry<String, List<String>> entry : CUSTOM_MAP.entrySet()) {
            List<String> aliasList = entry.getValue();
            if (aliasList.contains(inputName)) {
                // 找到标准题型名称（键），然后从枚举中查找对应的枚举实例
                String standardName = entry.getKey();
                for (CmsQuestionPatternEnum pattern : CmsQuestionPatternEnum.values()) {
                    if (pattern.getName().equals(standardName)) {
                        return pattern.getCode();
                    }
                }
            }
        }
        throw new IllegalArgumentException("未知的题型名称: " + inputName);
    }
}
