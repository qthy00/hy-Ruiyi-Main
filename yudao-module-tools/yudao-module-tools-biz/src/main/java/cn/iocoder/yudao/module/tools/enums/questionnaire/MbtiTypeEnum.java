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
public enum MbtiTypeEnum {

    INTJ("INTJ","2.1", "4", "1", "classpath:questionnaire/mbti-result/INTJ.json"),
    INTP("INTP","3.3", "5", "2", "classpath:questionnaire/mbti-result/INTP.json"),
    INFJ("INFJ","1.5", "2", "2", "classpath:questionnaire/mbti-result/INFJ.json"),
    INFP("INFP","4.4", "4", "5", "classpath:questionnaire/mbti-result/INFP.json"),
    ENFJ("ENFJ","2.5", "2", "3", "classpath:questionnaire/mbti-result/ENFJ.json"),
    ENFP("ENFP","8.1", "6", "10", "classpath:questionnaire/mbti-result/ENFP.json"),
    ISTJ("ISTJ","11.6", "16", "7", "classpath:questionnaire/mbti-result/ISTJ.json"),
    ISFJ("ISFJ","13.8", "8", "19", "classpath:questionnaire/mbti-result/ISFJ.json"),
    ESTJ("ESTJ","8.7", "11", "6", "classpath:questionnaire/mbti-result/ESTJ.json"),
    ESFJ("ESFJ","12.3", "7", "17", "classpath:questionnaire/mbti-result/ESFJ.json"),
    ISTP("ISTP","5.4", "9", "2", "classpath:questionnaire/mbti-result/ISTP.json"),
    ISFP("ISFP","8.8", "6", "10", "classpath:questionnaire/mbti-result/ISFP.json"),
    ESTP("ESTP","4.3", "6", "3", "classpath:questionnaire/mbti-result/ESTP.json"),
    ESFP("ESFP","8.5", "4", "10", "classpath:questionnaire/mbti-result/ESFP.json"),
    ENTJ("ENTJ","1.8", "3", "1", "classpath:questionnaire/mbti-result/ENTJ.json"),
    ENTP("ENTP","3.2", "5", "3", "classpath:questionnaire/mbti-result/ENTP.json");


    /**
     * 类型名称（可用于显示或查找）
     */
    private final String type;

    private final String globalPer;

    private final String malePer;

    private final String femalePer;

    /**
     * 对应的问卷 JSON 文件路径
     */
    private final String filePath;

    // name -> enum 映射缓存
    private static final Map<String, MbtiTypeEnum> NAME_ENUM_MAP = new HashMap<>();

    static {
        for (MbtiTypeEnum value : values()) {
            NAME_ENUM_MAP.put(value.getType(), value);
        }
    }

    /**
     * 根据 name 获取资源 Resource（需传入 ResourceLoader）
     */
    public static String getResourceByName(String name) {
        MbtiTypeEnum typeEnum = NAME_ENUM_MAP.get(name);
        return typeEnum != null ? typeEnum.getFilePath() : null;
    }


    public static MbtiTypeEnum getByName(String type) {
        return NAME_ENUM_MAP.get(type);
    }
}
