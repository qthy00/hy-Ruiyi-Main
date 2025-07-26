package cn.iocoder.yudao.module.tools.enums.questionnaire;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/16 12:09
 **/
@Getter
@AllArgsConstructor
public enum QuestionnaireTypeEnum {

    MBTI_BASIC(1, "mbti_basic", "MBTI基础班测试", "classpath:questionnaire/mbti_basic.json"),
    MBTI_PRO(2, "mbti_pro", "MBTI专业版测试", "classpath:questionnaire/mbti_pro.json"),
    MBTI_FULL(3, "mbti_full", "MBTI完整版测试", "classpath:questionnaire/mbti_full.json");

    /**
     * 类型编号
     */
    private final Integer type;

    /**
     * 类型名称（可用于显示或查找）
     */
    private final String name;

    /**
     * 类型名称（可用于显示或查找）
     */
    private final String label;

    /**
     * 对应的问卷 JSON 文件路径
     */
    private final String filePath;

    // name -> enum 映射缓存
    private static final Map<String, QuestionnaireTypeEnum> NAME_ENUM_MAP = new HashMap<>();

    static {
        for (QuestionnaireTypeEnum value : values()) {
            NAME_ENUM_MAP.put(value.getName(), value);
        }
    }

    /**
     * 根据 name 获取资源 Resource（需传入 ResourceLoader）
     */
    public static String getResourceByName(String name) {
        QuestionnaireTypeEnum typeEnum = NAME_ENUM_MAP.get(name);
        return typeEnum != null ? typeEnum.getFilePath() : null;
    }

    /**
     * 根据 name 获取 type
     */
    public static Integer getTypeByName(String name) {
        QuestionnaireTypeEnum typeEnum = NAME_ENUM_MAP.get(name);
        return typeEnum != null ? typeEnum.getType() : null;
    }

    public static QuestionnaireTypeEnum getByName(String name) {
        return NAME_ENUM_MAP.get(name);
    }

    public static String getLabelByType(Integer type) {
        for (QuestionnaireTypeEnum value : values()) {
            if (value.getType().equals(type)) {
                return value.getLabel();
            }
        }
        return null;
    }
}
