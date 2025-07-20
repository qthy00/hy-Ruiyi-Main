package cn.iocoder.yudao.module.tools.service.mentalTest.mbti;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.infra.enums.ErrorCodeConstants;
import cn.iocoder.yudao.module.tools.controller.app.mentalTest.mbti.vo.MbtiResult;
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
import java.io.IOException;
import java.io.InputStream;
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

        List<Questionnaire> questions;
        try (InputStream inputStream = resource.getInputStream()) {
            questions = JsonUtils.parseArray(inputStream, Questionnaire.class);
        } catch (IOException e) {
            log.error("加载问卷失败", e);
            throw exception(TEST_QUESTIONNAIRE_NOT_EXISTS);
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
        Resource resource = resourceLoader.getResource("classpath:questionnaire/mbti_from_200.json");
        try {
            File file = resource.getFile();
            List<Question> questions = JsonUtils.parseArray(file, Question.class);

            List<Questionnaire> questionsFor = new ArrayList<>();
            int index = 1;
            for (Question question : questions) {
                List<Question.Option> collect = new ArrayList<>(new HashSet<>(question.getOption()));
                String characterType1 = collect.getFirst().getCharacter_type();
                String characterType2 = collect.getLast().getCharacter_type();

                Questionnaire q = new Questionnaire();
                q.setId(index);
                q.setText(question.getName());
                q.setDimension("");
                q.setOptionA(collect.getFirst().getName());
                q.setOptionB(collect.getLast().getName());
                q.setOptionAValue(characterType1);
                q.setOptionBValue(characterType2);

                if("S".equals(characterType1) || "S".equals(characterType2)){
                    q.setDimension("SN");
                }

                if("T".equals(characterType1) || "T".equals(characterType2)){
                    q.setDimension("TF");
                }

                if("E".equals(characterType1) || "E".equals(characterType2)){
                    q.setDimension("EI");
                }

                if("J".equals(characterType1) || "J".equals(characterType2)){
                    q.setDimension("JP");
                }

                questionsFor.add(q);
                index++;
            }
            File outputFile = new File("D:\\Lilia\\CMS\\HY-Cms\\yudao-module-tools\\yudao-module-tools-biz\\src\\main\\resources\\questionnaire\\mbti_full.json");
            JsonUtils.toJsonPrettyFile(outputFile, questionsFor);
        } catch (Exception e) {
            log.error("解析数据失败", e);
        }


    }


    @Data
    public static class Question {
        private Integer id;
        private String name;
        private String type;
        private String infoname;
        private List<Option> option;

        @Data
        public static class Option {
            private Integer id;
            private String code;
            private String name;
            private Integer question_id;
            private String character_type;
        }
    }


}
