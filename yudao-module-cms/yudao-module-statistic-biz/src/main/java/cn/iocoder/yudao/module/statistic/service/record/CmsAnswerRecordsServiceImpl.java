package cn.iocoder.yudao.module.statistic.service.record;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.util.collection.CollectionUtils;
import cn.iocoder.yudao.module.statistic.controller.admin.mistakes.vo.CmsExamMistakesSaveReqVO;
import cn.iocoder.yudao.module.statistic.controller.app.record.vo.AppAnswerRecordsSaveReqVO;
import cn.iocoder.yudao.module.statistic.controller.app.record.vo.AppQuestionRecordsReqVO;
import cn.iocoder.yudao.module.statistic.dal.dataobject.mistakes.CmsExamMistakesDO;
import cn.iocoder.yudao.module.statistic.service.mistakes.CmsExamMistakesService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import cn.iocoder.yudao.module.statistic.controller.admin.record.vo.*;
import cn.iocoder.yudao.module.statistic.dal.dataobject.record.CmsAnswerRecordsDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.statistic.dal.mysql.record.CmsAnswerRecordsMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.statistic.enums.ErrorCodeConstants.*;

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
    public Boolean createExerciseRecords(AppAnswerRecordsSaveReqVO createReqVO) {
        return handleExerciseRecords(createReqVO, true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateExerciseRecords(AppAnswerRecordsSaveReqVO updateReqVO) {
        return handleExerciseRecords(updateReqVO, false);
    }

    private Boolean handleExerciseRecords(AppAnswerRecordsSaveReqVO reqVO, boolean isCreate) {
        if (reqVO.getQuestions().isEmpty()) {
            return false;
        }

        // 设置 UID
        reqVO.getQuestions().forEach(question -> question.setUid(reqVO.getUid()));

        // 1. 获取用户答题记录并构建映射表
        Map<Long, CmsAnswerRecordsDO> recordMap = cmsAnswerRecordsMapper
                .selectByUid(reqVO.getUid())
                .stream()
                .collect(Collectors.toMap(CmsAnswerRecordsDO::getQuestionId, Function.identity()));

        // 2. 初始化插入和更新列表
        List<CmsAnswerRecordsDO> insertList = isCreate ? new ArrayList<>() : null;
        List<CmsAnswerRecordsDO> updateList = new ArrayList<>();
        List<CmsExamMistakesDO> mistakesToUpdate = new ArrayList<>();
        List<CmsExamMistakesDO> mistakesToInsert = isCreate ? new ArrayList<>() : null;
        List<Long> mistakesToDelete = isCreate ? null : new ArrayList<>();

        // 3. 处理答题记录与错题记录
        for (CmsAnswerRecordsDO question : reqVO.getQuestions()) {
            processAnswerRecord(question, recordMap, insertList, updateList);
            processMistakeRecord(question, mistakesToUpdate, mistakesToInsert, mistakesToDelete);
        }
        // 4. 批量插入和更新答题记录
        batchInsertOrUpdate(insertList, updateList);
        // 5. 批量插入和更新错题记录
        batchInsertOrUpdateMistakes(mistakesToInsert, mistakesToUpdate);
        // 6. 如果是更新操作，批量删除错题集记录
        if (!isCreate && !mistakesToDelete.isEmpty()) {
            cmsExamMistakesService.batchDeleteByIds(mistakesToDelete);
        }
        return true;
    }

    private void processAnswerRecord(CmsAnswerRecordsDO question,
                                     Map<Long, CmsAnswerRecordsDO> recordMap, List<CmsAnswerRecordsDO> insertList, List<CmsAnswerRecordsDO> updateList) {
        CmsAnswerRecordsDO record = recordMap.get(question.getQuestionId());
        // 如果记录不存在，则直接加入插入列表
        if (record == null) {
            insertList.add(question);
            return;
        }
        // 如果记录存在且正确性发生变化，则更新记录
        if (!Objects.equals(record.getCorrect(), question.getCorrect())) {
            record.setCorrect(question.getCorrect());
            record.setUserAnswer(question.getUserAnswer());
            updateList.add(record);
        }
    }

    private void processMistakeRecord(CmsAnswerRecordsDO question,
                                      List<CmsExamMistakesDO> mistakesToUpdate,
                                      List<CmsExamMistakesDO> mistakesToInsert,
                                      List<Long> mistakesToDelete) {
        // 查询是否已有错题记录
        CmsExamMistakesDO mistake = cmsExamMistakesService.selectByUidAndQuestionId(question.getUid(), question.getQuestionId());
        // 如果记录不存在且回答错误则新增错题记录
        if (mistake == null) {
            if (!question.getCorrect()) {
                CmsExamMistakesDO newMistake = new CmsExamMistakesDO()
                        .setUid(question.getUid())
                        .setQuestionId(question.getQuestionId())
                        .setMistakeCount(1);
                mistakesToInsert.add(newMistake);
            }
            return;
        }
        // 如果答对了问题，删除错题记录
        if(question.getCorrect()){
            mistakesToDelete.add(mistake.getId());
        }else{
            // 如果答错了，更新错题记录
            mistake.setMistakeCount(mistake.getMistakeCount() + 1);
            mistakesToUpdate.add(mistake);
        }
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

    private void batchInsertOrUpdateMistakes(List<CmsExamMistakesDO> mistakesToInsert, List<CmsExamMistakesDO> mistakesToUpdate) {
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