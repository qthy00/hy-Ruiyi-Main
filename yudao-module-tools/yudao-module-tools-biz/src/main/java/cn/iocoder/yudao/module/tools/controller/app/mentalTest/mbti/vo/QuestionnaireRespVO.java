package cn.iocoder.yudao.module.tools.controller.app.mentalTest.mbti.vo;

import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/11 11:21
 **/
@Data
public class QuestionnaireRespVO {

    private Long sessionId;

    private List<Question> questionList;


    @Data
    public static class Question {

        private Integer id;

        private String text; // 问题文本

        private List<Option> options; // 选项
    }

    @Data
    public static class Option {

        private String key;

        private String value;

        private Boolean selected;
    }
}
