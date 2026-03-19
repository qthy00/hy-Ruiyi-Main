package cn.iocoder.yudao.module.tools.controller.app.mentalTest.mbti.vo;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/11 09:59
 **/

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MbtiResult {

    private String type;
    private List<Letter> charList;
    private List<Progress> dimensions;
    private Proportion proportion;
    private String title;
    private String subTitle;
    private String description;
    private Item motto;
    /**
     * 价值观
     */
    private String values;
    /**
     * 他人印象
     */
    private String impressions;
    private List<Item> strengths;
    private List<Item> weaknesses;
    private List<Item> growthSuggestions;
    private List<Item> achievementDrivers;
    private List<Role> rolesAnalysis;
    private List<Career> careerAdvice;
    private List<Item> pitfallAdvice;
    private Romantic romanticProfile;
    private String summary;
    private Representative representative;
    private List<String> personalityKeywords;

    @Data
    public static class Representative {
        private List<Celebrity> celebrities;
        private List<String> commonThreads;
    }

    @Data
    public static class Celebrity {
        private String name;
        private String field;
        private List<String> traits;
        private String typeConfirmation;
    }


    @Data
    public static class Romantic {
        private String loveCharacteristics;
        private List<String> loveSuggestions;
        private String partnerPerception;
        private Compatibility compatibilityWithTypes;
        private String attachmentStyleNote;
    }

    @Data
    public static class Compatibility {
        private List<Item> highCompatibility;
        private List<Item> moderateCompatibility;
        private List<Item> requiresEffort;
        private List<Item> challengingCompatibility;
        private List<String> newInsights;
    }

    @Data
    public static class Career {
        private String workType;
        private String description;
        private List<String> recommendedJobs;
    }

    @Data
    public static class Role {
        private String role;
        private String title;
        private String content;
        private List<String> strengths;
        private List<String> potentialPitfalls;
        private List<String> growthSuggestions;
    }



    @Data
    public static class Proportion {
        private String global;
        private String male;
        private String female;
    }

    @Data
    public static class Progress {
        private String label;       // 中文描述，如：内向(I) - 外向(E)
        private String percentage;  // 如：78% - 22%
        private Integer leftPercent;
        private Integer rightPercent;
        private String leftColor;
        private String rightColor;
    }

    @Data
    public static class Letter {
        private String dimensions;
        private String letter;
        private String labelEn;
        private String label;
        private String description;
    }


    @Data
    public static class Item {
        private String title;
        private String content;
    }
}
