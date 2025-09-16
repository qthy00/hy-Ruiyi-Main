package cn.iocoder.yudao.module.statistic.service.record;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import cn.iocoder.yudao.module.cms.enums.CmsQuestionPatternEnum;
import cn.iocoder.yudao.module.cms.service.content.question.CmsQuestionService;
import cn.iocoder.yudao.module.statistic.controller.admin.record.vo.CmsAnswerRecordsPageReqVO;
import cn.iocoder.yudao.module.statistic.controller.admin.record.vo.CmsAnswerRecordsSaveReqVO;
import cn.iocoder.yudao.module.statistic.controller.app.record.vo.AppAnswerRecordsSaveReqVO;
import cn.iocoder.yudao.module.statistic.dal.dataobject.mistakes.CmsExamMistakesDO;
import cn.iocoder.yudao.module.statistic.dal.dataobject.record.CmsAnswerRecordsDO;
import cn.iocoder.yudao.module.statistic.dal.mysql.record.CmsAnswerRecordsMapper;
import cn.iocoder.yudao.module.statistic.service.mistakes.CmsExamMistakesService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.statistic.enums.ErrorCodeConstants.CMS_ANSWER_RECORDS_NOT_EXISTS;

/**
 * 用户答题记录 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
@Slf4j
public class CmsAnswerRecordsServiceImpl implements CmsAnswerRecordsService {

    @Resource
    private CmsQuestionService questionService;

    @Resource
    private CmsAnswerRecordsMapper cmsAnswerRecordsMapper;

    @Resource
    private CmsExamMistakesService cmsExamMistakesService;

    @Override
    public Long createCmsAnswerRecords(CmsAnswerRecordsSaveReqVO createReqVO) {
        // 插入
        CmsAnswerRecordsDO cmsAnswerRecords = BeanUtils.toBean(createReqVO, CmsAnswerRecordsDO.class);
        cmsAnswerRecordsMapper.insert(cmsAnswerRecords);
        // 返回
        return cmsAnswerRecords.getId();
    }

    @Override
    public void updateCmsAnswerRecords(CmsAnswerRecordsSaveReqVO updateReqVO) {
        // 校验存在
        validateCmsAnswerRecordsExists(updateReqVO.getId());
        // 更新
        CmsAnswerRecordsDO updateObj = BeanUtils.toBean(updateReqVO, CmsAnswerRecordsDO.class);
        cmsAnswerRecordsMapper.updateById(updateObj);
    }

    @Override
    public void deleteCmsAnswerRecords(Long id) {
        // 校验存在
        validateCmsAnswerRecordsExists(id);
        // 删除
        cmsAnswerRecordsMapper.deleteById(id);
    }

    private void validateCmsAnswerRecordsExists(Long id) {
        if (cmsAnswerRecordsMapper.selectById(id) == null) {
            throw exception(CMS_ANSWER_RECORDS_NOT_EXISTS);
        }
    }


    @Override
    public CmsAnswerRecordsDO getCmsAnswerRecords(Long id) {
        return cmsAnswerRecordsMapper.selectById(id);
    }

    @Override
    public PageResult<CmsAnswerRecordsDO> getCmsAnswerRecordsPage(CmsAnswerRecordsPageReqVO pageReqVO) {
        return cmsAnswerRecordsMapper.selectPage(pageReqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean createExerciseRecords(AppAnswerRecordsSaveReqVO reqVO) {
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
        processMistakeRecords(questionMap, questionAnswerMap, reqVO.getUserId());
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateExerciseRecords(AppAnswerRecordsSaveReqVO updateReqVO) {
        return handleExerciseRecords(updateReqVO);
    }

    private Boolean handleExerciseRecords(AppAnswerRecordsSaveReqVO reqVO) {
        return true;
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


    private void processMistakeRecords(Map<Long, CmsQuestionDO> questionMap,
                                     Map<Long, Boolean> questionAnswerMap,
                                     Long userId) {

        questionAnswerMap.forEach((questionId, isCorrect) -> {
            if (Boolean.FALSE.equals(isCorrect)) {
                CmsQuestionDO question = questionMap.get(questionId);
                if (question != null) { // 增加空值保护
                    processMistakeRecord(question, userId);
                }
            }
        });
    }

    private void processMistakeRecord(CmsQuestionDO question,
                                      Long userId) {
        // 查询是否已有错题记录
        CmsExamMistakesDO existingMistake = cmsExamMistakesService.selectByUidAndQuestionId(userId, question.getId());
        if(existingMistake == null){
            existingMistake = new CmsExamMistakesDO()
                    .setUserId(userId)
                    .setQuestionId(question.getId())
                    .setMistakeCount(1)
                    .setSystemReason(question.getPoint());
        }else {
            existingMistake.setMistakeCount(existingMistake.getMistakeCount() + 1);
        }
        existingMistake.setLastReviewTime(LocalDateTime.now());
        cmsExamMistakesService.createOrUpdateCmsExamMistakes(existingMistake);
    }

    private void batchInsertOrUpdate(List<CmsAnswerRecordsDO> insertList, List<CmsAnswerRecordsDO> updateList) {
        // 批量插入
        if (CollUtil.isNotEmpty(insertList)) {
            log.info("批量插入答题记录，数量: {}", insertList.size());
            cmsAnswerRecordsMapper.insertBatch(insertList);
        }

        // 批量更新
        if (CollUtil.isNotEmpty(updateList)) {
            log.info("批量更新答题记录，数量: {}", updateList.size());
            cmsAnswerRecordsMapper.updateBatch(updateList);
        }
    }

    private void batchInsertOrUpdateMistakes
            (List<CmsExamMistakesDO> mistakesToInsert, List<CmsExamMistakesDO> mistakesToUpdate) {
        // 批量插入错题集记录
        if (CollUtil.isNotEmpty(mistakesToInsert)) {
            log.info("批量插入错题集记录，数量: {}", mistakesToInsert.size());
            cmsExamMistakesService.insertBatch(mistakesToInsert);
        }

        // 批量更新错题集记录
        if (CollUtil.isNotEmpty(mistakesToUpdate)) {
            log.info("批量更新错题集记录，数量: {}", mistakesToUpdate.size());
            cmsExamMistakesService.updateBatch(mistakesToUpdate);
        }
    }


}