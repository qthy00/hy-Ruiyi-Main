package cn.iocoder.yudao.module.cms.member.service.qBank.record;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import cn.iocoder.yudao.module.cms.enums.CmsQuestionPatternEnum;
import cn.iocoder.yudao.module.cms.member.controller.app.qBank.record.vo.AppAnswerRecordsSaveReqVO;
import cn.iocoder.yudao.module.cms.member.controller.app.qBank.record.vo.AppQuestionAnswerRespVO;
import cn.iocoder.yudao.module.cms.service.content.question.CmsQuestionService;
import cn.iocoder.yudao.module.member.dal.dataobject.qBank.mistakes.CmsExamMistakesDO;
import cn.iocoder.yudao.module.member.dal.dataobject.qBank.record.CmsAnswerRecordsDO;
import cn.iocoder.yudao.module.member.dal.mysql.qBank.record.CmsAnswerRecordsMapper;
import cn.iocoder.yudao.module.member.service.qBank.mistakes.CmsExamMistakesService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 用户答题记录 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
@Slf4j
public class QBankMemberRecordsServiceImpl implements QBankMemberRecordsService {

    @Resource
    private CmsQuestionService questionService;

    @Resource
    private CmsAnswerRecordsMapper cmsAnswerRecordsMapper;

    @Resource
    private CmsExamMistakesService cmsExamMistakesService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<AppQuestionAnswerRespVO> createExerciseRecords(AppAnswerRecordsSaveReqVO reqVO) {
        // 1. 获取题目信息，验证答案正确性
        List<CmsQuestionDO> questions = questionService.getQuestionList(reqVO.getContentId());
        Map<Long, CmsQuestionDO> questionMap = questions.stream()
                .collect(Collectors.toMap(CmsQuestionDO::getId, v -> v));
        if (CollUtil.isEmpty(questions)) {
            throw new RuntimeException("题目不存在");
        }
        CmsQuestionDO mainQuestion = questions.getFirst();
        // 2. 判断答案是否正确（服务端二次校验）
        Map<Long, Boolean> questionAnswerMap = validateAnswers(reqVO, questions, mainQuestion);
        // 3. 保存答题记录
        saveAnswerRecords(reqVO, questionAnswerMap);
        // 4. 处理答题记录与错题记录
        processMistakeRecords(questionMap, questionAnswerMap, reqVO.getUserId(), reqVO.getTypeName(), reqVO.getIsMistake());

        return BeanUtils.toBean(questions, AppQuestionAnswerRespVO.class);
    }

    /**
     * 保存答题记录
     */
    private void saveAnswerRecords(AppAnswerRecordsSaveReqVO reqVO, Map<Long, Boolean> questionAnswerMap) {
        // 获取用户针对当前题目的答案
        List<CmsAnswerRecordsDO> records = questionAnswerMap
                .entrySet()
                .stream()
                .map(entry -> {
                    String userAnswer = reqVO.getUserAnswer().get(entry.getKey());
                    return BeanUtils.toBean(reqVO, CmsAnswerRecordsDO.class)
                            .setAnswer(userAnswer)
                            .setQuestionId(entry.getKey())
                            .setCorrect(entry.getValue());
                })
                .toList();

        cmsAnswerRecordsMapper.insertBatch(records);
    }

    private void processMistakeRecords(Map<Long, CmsQuestionDO> questionMap,
                                       Map<Long, Boolean> questionAnswerMap,
                                       Long userId, String typeName,
                                       Boolean isMistake) {

        questionAnswerMap.forEach((questionId, isCorrect) -> {
            if (Boolean.FALSE.equals(isCorrect)) {
                CmsQuestionDO question = questionMap.get(questionId);
                if (question != null) { // 增加空值保护
                    processMistakeRecord(question, userId, typeName);
                }
            } else if (Boolean.TRUE.equals(isMistake)) {
                removeMistakeRecord(questionId,userId);
            }
        });
    }

    private void removeMistakeRecord(Long questionId, Long userId) {
        CmsExamMistakesDO existingMistake = cmsExamMistakesService.selectByUidAndQuestionId(userId, questionId);
        if (existingMistake != null) {
            existingMistake.setIsMastered( true );
            cmsExamMistakesService.createOrUpdateCmsExamMistakes(existingMistake);
        }
    }

    @Override
    public void processMistakeRecord(CmsQuestionDO question,
                                     Long userId, String typeName) {
        // 查询是否已有错题记录
        CmsExamMistakesDO existingMistake = cmsExamMistakesService.selectByUidAndQuestionId(userId, question.getId());
        if(existingMistake == null){
            existingMistake = new CmsExamMistakesDO()
                    .setUserId(userId)
                    .setQuestionId(question.getId())
                    .setMistakeCount(1)
                    .setTypeName(typeName)
                    .setSystemReason(question.getPoint());
        }else {
            existingMistake.setMistakeCount(existingMistake.getMistakeCount() + 1);
            existingMistake.setIsMastered( false);
        }
        existingMistake.setLastReviewTime(LocalDateTime.now());
        cmsExamMistakesService.createOrUpdateCmsExamMistakes(existingMistake);
    }

    @Override
    public Long selectCountByCategoryId(Long categoryId, Long userId) {
        return cmsAnswerRecordsMapper.selectCountByCategoryId(categoryId, userId);
    }

    /**
     * 验证答案正确性
     */
    private Map<Long, Boolean> validateAnswers(AppAnswerRecordsSaveReqVO reqVO,
                                               List<CmsQuestionDO> questions,
                                               CmsQuestionDO mainQuestion) {
        Map<Long, Boolean> questionAnswerMap = new HashMap<>();
        CmsQuestionPatternEnum mainType = CmsQuestionPatternEnum.fromCode(mainQuestion.getType());

        if (mainType == CmsQuestionPatternEnum.COMPOSITE) {
            // 处理复合题型
            for (CmsQuestionDO subQuestion : questions) {
                boolean isSubCorrect = validateSingleAnswer(reqVO,
                        subQuestion.getId(),
                        subQuestion.getAnswer(),
                        subQuestion.getParentSonType());
                questionAnswerMap.put(subQuestion.getId(), isSubCorrect);
            }
        } else {
            // 处理单一题型
            boolean isCorrect = validateSingleAnswer(reqVO,
                    mainQuestion.getId(),
                    mainQuestion.getAnswer(),
                    mainQuestion.getType());
            questionAnswerMap.put(mainQuestion.getId(), isCorrect);
        }

        return questionAnswerMap;
    }


    /**
     * 验证单个题目的答案
     */
    private boolean validateSingleAnswer(AppAnswerRecordsSaveReqVO reqVO,
                                         Long questionId,
                                         String correctAnswer,
                                         Integer questionType) {
        // 获取用户针对当前题目的答案
        String userAnswer = reqVO.getUserAnswer().get(questionId);

        // 如果用户未答题，视为错误
        if (userAnswer == null) {
            return false;
        }

        CmsQuestionPatternEnum type = CmsQuestionPatternEnum.fromCode(questionType);
        if (type == null) {
            return true; // 未知题型默认视为正确
        }

        return switch (type) {
            case SINGLE, FILL_IN, SHORT_ANSWER -> Objects.equals(correctAnswer, userAnswer);
            case MULTIPLE, UNDEFINED -> StrUtils.isEqual(correctAnswer, userAnswer);
            default -> true;
        };
    }


}