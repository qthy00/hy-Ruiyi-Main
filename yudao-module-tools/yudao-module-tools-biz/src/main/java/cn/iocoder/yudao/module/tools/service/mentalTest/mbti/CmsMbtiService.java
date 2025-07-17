package cn.iocoder.yudao.module.tools.service.mentalTest.mbti;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.infra.enums.ErrorCodeConstants;
import cn.iocoder.yudao.module.tools.controller.app.mentalTest.mbti.vo.QuestionnaireRespVO;
import cn.iocoder.yudao.module.tools.dal.dataobject.testSession.Questionnaire;
import cn.iocoder.yudao.module.tools.dal.mysql.testSession.TestSessionMapper;
import cn.iocoder.yudao.module.tools.enums.questionnaire.QuestionnaireTypeEnum;
import cn.iocoder.yudao.module.tools.service.testSession.TestSessionService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.*;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.tools.enums.ErrorCodeConstants.TEST_QUESTIONNAIRE_NOT_EXISTS;
import static cn.iocoder.yudao.module.tools.enums.ErrorCodeConstants.TEST_QUESTIONNAIRE_PASS_FAILED;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/9 11:58
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class CmsMbtiService {

    private static final String[] DIMENSIONS = {"E", "I", "N", "S", "T", "F", "J", "P"};

    private final TestSessionService sessionService;

    private final ResourceLoader resourceLoader;

    public QuestionnaireRespVO getQuestionnaire(Long userId, Long siteId, String type) {
        QuestionnaireTypeEnum questionnaireType = QuestionnaireTypeEnum.getByName(type);
        if (questionnaireType == null) {
            throw exception(TEST_QUESTIONNAIRE_NOT_EXISTS);
        }

        String resourcePath = questionnaireType.getFilePath();
        if(resourcePath == null) {
            throw exception(TEST_QUESTIONNAIRE_NOT_EXISTS);
        }

        Resource resource = resourceLoader.getResource(resourcePath);
        if (!resource.exists()) {
            throw exception(TEST_QUESTIONNAIRE_NOT_EXISTS);
        }

        List<Questionnaire> questions = List.of();

        try {
            File file = resource.getFile();
            questions = JsonUtils.parseArray(file, Questionnaire.class);
        } catch (Exception e) {
            log.error("解析问卷数据失败", e);
        }

        if (CollUtil.isEmpty(questions)) {
            throw exception(TEST_QUESTIONNAIRE_PASS_FAILED);
        }
        List<QuestionnaireRespVO.Question> questionList = questions.stream()
                .map(this::convertToQuestionVO)
                .toList();

        Long sessionId = sessionService.initTestSession(userId, siteId, QuestionnaireTypeEnum.getTypeByName(type));

        QuestionnaireRespVO respVO = new QuestionnaireRespVO();
        respVO.setQuestionList(questionList);
        respVO.setSessionId(sessionId);
        return respVO;
    }


    private QuestionnaireRespVO.Question convertToQuestionVO(Questionnaire question) {
        QuestionnaireRespVO.Question q = new QuestionnaireRespVO.Question();
        q.setId(question.getId());
        q.setText(question.getText());
        q.setOptions(Arrays.asList(
                createOption("A", question.getOptionA()),
                createOption("B", question.getOptionB())
        ));
        return q;
    }

    private QuestionnaireRespVO.Option createOption(String key, String value) {
        QuestionnaireRespVO.Option option = new QuestionnaireRespVO.Option();
        option.setKey(key);
        option.setValue(value);
        option.setSelected(false);
        return option;
    }

    public void addQuestion() {
        try {
            File file = new File("C:\\Users\\qthy-Lilia\\Desktop\\question.json");
            List<Question> questions = JsonUtils.parseArray(file, Question.class);

            List<Questionnaire> questionsFor = new ArrayList<>();
            int index = 1;
            for (Question question : questions) {
                List<Question.Option> collect = new ArrayList<>(new HashSet<>(question.getOptions()));
                Questionnaire q = new Questionnaire();
                q.setId(index);
                q.setText(question.getQuestion_description());
                q.setDimension("");
                q.setOptionA(collect.getFirst().getOption());
                q.setOptionB(collect.getLast().getOption());
                q.setOptionAValue("");
                q.setOptionBValue("");

                questionsFor.add(q);
                index++;
            }
            File outputFile = new File("C:\\Users\\qthy-Lilia\\Desktop\\question.json");
            JsonUtils.toJsonPrettyFile(outputFile, questionsFor);
        } catch (Exception e) {
            log.error("解析数据失败", e);
        }


    }

    @Data
    public static class Question {
        private Long assessmentQuestionId;
        private String question_id_str;
        private String question_description;
        private List<Option> options;
        private Integer user_option_choice;
        private Integer user_response_time;
        private String sound_url;


        @Data
        public static class Option {
            private String option;
        }
    }


}
