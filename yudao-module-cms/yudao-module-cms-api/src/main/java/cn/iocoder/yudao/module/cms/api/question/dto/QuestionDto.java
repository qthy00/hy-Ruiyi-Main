package cn.iocoder.yudao.module.cms.api.question.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/6 19:23
 **/
@Data
public class QuestionDto {
    private Long id;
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
    private Integer subjected;
    private Long parentId;
    private Integer parentSonPattern;
    private Integer parentSonOrder;
    private String parentQuestion;
    private Integer questionYear;
    private Long fingerprint;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Boolean deleted;
    private Long tenantId;
}
