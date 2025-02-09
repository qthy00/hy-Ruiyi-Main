package cn.iocoder.yudao.module.search.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/1/20 21:59
 **/
@Data
@NoArgsConstructor
public class CmsQuestionDoc {
    private String id;
    private Integer pattern;
    private Integer questionType;
    private Integer difficulty;
    private String content;
    private String optionBox;
    private String answer;
    private String analysis;
    private String point;
    private Long num;
    private Long correctNum;
    private Long siteId;
    private Long parentId;
    private Integer parentSonOrder;
    private Integer parentSonPattern;
    private String parentQuestion;
    private Boolean subjected;
    private Boolean deleted;
    private Boolean duplicated;
    private Long tenantId;
    private String createTime;
    private String  updateTime;
    private Long fingerprint;
    private List<Category> categories;

    @Data
    @NoArgsConstructor
    public static class Category {
        private Long categoryId;
        private String categoryName;
        private Long subjectId;
        private String subjectName;
        private Long chapterId;
        private String chapterName;
        private Long sectionId;
        private String sectionName;
    }


}
