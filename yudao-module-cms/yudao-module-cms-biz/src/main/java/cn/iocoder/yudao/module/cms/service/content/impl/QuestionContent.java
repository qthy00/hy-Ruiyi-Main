package cn.iocoder.yudao.module.cms.service.content.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.cms.listener.event.AfterQuestionSaveEvent;
import cn.iocoder.yudao.module.cms.service.content.question.CmsQuestionService;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;


/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 20:50
 **/


public class QuestionContent extends AbstractContent<List<CmsQuestionDO>> {

    private CmsQuestionService questionService;

    private CmsResourceService resourceService;

    public CmsQuestionService getQuestionService() {
        if (Objects.isNull(this.questionService)) {
            this.questionService = SpringUtils.getBean(CmsQuestionService.class);
        }
        return this.questionService;
    }

    public CmsResourceService getResourceService() {
        if (Objects.isNull(this.resourceService)) {
            this.resourceService = SpringUtils.getBean(CmsResourceService.class);
        }
        return this.resourceService;
    }

    @Override
    public String getContentType() {
        return QuestionContentType.ID;
    }

    @Override
    protected void add0() {
        List<CmsQuestionDO> questionList = this.getExtendEntity();
        if (CollUtil.isEmpty(questionList)) return;

        CmsContentDO content = this.getContentEntity();
        Long contentId = content.getId();
        Long siteId = content.getSiteId();
        boolean hasMultipleQuestions = questionList.size() > 1;
        int hasSubject = hasSubject(content.getClassifications()) ? 1 : 0;


        for (int i = 0; i < questionList.size(); i++) {
            CmsQuestionDO question = questionList.get(i);
            question.setId(IdUtils.getSnowflakeId());
            populateCommonFields(question, i, contentId, siteId, hasMultipleQuestions, hasSubject);
            this.getQuestionService().setQuestionFingerprint(question);
        }
        this.getQuestionService().dao().saveBatch(questionList);

        List<CmsClassificationsReqVO> classifications = content.getClassifications();
        if (CollUtil.isNotEmpty(questionList)) {
            questionList.forEach(q -> q.setClassifications(classifications));
            SpringUtil.publishEvent(new AfterQuestionSaveEvent(this, questionList, siteId));
        }


    }

    @Override
    protected void save0() {
        CmsContentDO content = this.getContentEntity();
        Long contentId = content.getId();
        Long siteId = content.getSiteId();
        int hasSubject = hasSubject(content.getClassifications()) ? 1 : 0;

        Long copyId = contentId;
        if(IdUtils.validate(copyId) && ContentCopyType.isMapping(content.getCopyType())){
            copyId = content.getCopyId();
        }

        // 链接或映射内容直接删除所有数据
        if (!this.hasExtendEntity()) {
            this.getQuestionService().dao().remove(new LambdaQueryWrapper<CmsQuestionDO>()
                    .eq(CmsQuestionDO::getContentId, copyId));
            return;
        }
        List<CmsQuestionDO> questionList = this.getExtendEntity();
        // 先删除旧数据
        List<Long> validIds = questionList.stream()
                .map(CmsQuestionDO::getId)
                .filter(IdUtils::validate)
                .toList();

        List<CmsQuestionDO> toDelete = this.getQuestionService().dao().list(
                new LambdaQueryWrapper<CmsQuestionDO>()
                        .eq(CmsQuestionDO::getContentId, copyId)
                        .notIn(!validIds.isEmpty(), CmsQuestionDO::getId, validIds)
        );
        List<Long> deleteIds = toDelete.stream().map(CmsQuestionDO::getId).toList();
        this.getQuestionService().dao().removeBatchByIds(deleteIds);

        // 查找需要修改的数据
        Map<Long, CmsQuestionDO> existingMap = this.getQuestionService().dao().lambdaQuery()
                .eq(CmsQuestionDO::getContentId, copyId)
                .list()
                .stream()
                .collect(Collectors.toMap(CmsQuestionDO::getId, q -> q));

        boolean hasMultipleQuestions = questionList.size() > 1 ||
                (questionList.getFirst() != null && questionList.getFirst().getType() == 8);

        for (int i = 0; i < questionList.size(); i++) {
            CmsQuestionDO question = questionList.get(i);
            if (IdUtils.validate(question.getId()) && existingMap.containsKey(question.getId())) {
                CmsQuestionDO dbQuestion = existingMap.get(question.getId());
                updateExistingQuestion(dbQuestion, question, i, copyId, hasMultipleQuestions, hasSubject);
                this.getQuestionService().dao().updateById(dbQuestion);

            } else {
                question.setId(IdUtils.getSnowflakeId());
                populateCommonFields(question, i, copyId, siteId, hasMultipleQuestions, hasSubject);
                this.getQuestionService().setQuestionFingerprint(question);
                this.getQuestionService().dao().save(question);

            }
        }

        //同步更新Elastic数据
        List<CmsClassificationsReqVO> classifications = content.getClassifications();
        if (CollUtil.isNotEmpty(questionList)) {
            questionList.forEach(q -> q.setClassifications(classifications));
            SpringUtil.publishEvent(new AfterQuestionSaveEvent(this, questionList, deleteIds, content.getSiteId()));
        }


    }


    @Override
    protected void delete0() {
        if (this.hasExtendEntity()) {
            this.getQuestionService().dao()
                    .deleteByContentIdAndBackup(this.getContentEntity().getId(), this.getOperator().getId().toString());
        }
    }


    @Override
    public void copyTo0(CmsContentDO newContent, Integer copyType) {
        if (this.hasExtendEntity() && ContentCopyType.isIndependence(copyType)) {
            List<CmsQuestionDO> newQuestion = this.getQuestionService().getQuestionList(this.getContentEntity().getId());
            for (CmsQuestionDO question : newQuestion) {
                question.setId(IdUtils.getSnowflakeId());
                question.setContentId(newContent.getId());
                question.setSubjected(0);
                question.setSiteId(newContent.getSiteId());
                this.getQuestionService().dao().save(question);
            }
        }
    }


    public void update(Boolean isSubject) {
        CmsContentDO content = this.getContentEntity();
        Long contentId = content.getId();
        Long siteId = content.getSiteId();

        List<CmsQuestionDO> questionList = this.getExtendEntity();
        // 先删除旧数据
        List<Long> validIds = questionList.stream()
                .map(CmsQuestionDO::getId)
                .filter(IdUtils::validate)
                .toList();

        List<CmsQuestionDO> toDelete = this.getQuestionService().dao().list(
                new LambdaQueryWrapper<CmsQuestionDO>()
                        .eq(CmsQuestionDO::getContentId, contentId)
                        .notIn(!validIds.isEmpty(), CmsQuestionDO::getId, validIds)
        );
        List<Long> deleteIds = toDelete.stream().map(CmsQuestionDO::getId).toList();
        this.getQuestionService().dao().removeBatchByIds(deleteIds);

        // 查找需要修改的数据
        Map<Long, CmsQuestionDO> existingMap = this.getQuestionService().dao().lambdaQuery()
                .eq(CmsQuestionDO::getContentId, contentId)
                .list()
                .stream()
                .collect(Collectors.toMap(CmsQuestionDO::getId, q -> q));

        boolean hasMultipleQuestions = questionList.size() > 1;
        Integer oldSubjected = questionList.getFirst().getSubjected();
        int hasSubject = !isSubject ?
                ( oldSubjected == null ? 0 : oldSubjected) :
                ( hasSubject(content.getClassifications()) ? 1 : 0 );

        for (int i = 0; i < questionList.size(); i++) {
            CmsQuestionDO question = questionList.get(i);
            if (IdUtils.validate(question.getId()) && existingMap.containsKey(question.getId())) {
                CmsQuestionDO dbQuestion = existingMap.get(question.getId());
                updateExistingQuestion(dbQuestion, question, i, contentId, hasMultipleQuestions, hasSubject);
                this.getQuestionService().dao().updateById(dbQuestion);

            } else {
                question.setId(IdUtils.getSnowflakeId());
                populateCommonFields(question, i, contentId, siteId, hasMultipleQuestions, hasSubject);
                this.getQuestionService().setQuestionFingerprint(question);
                this.getQuestionService().dao().save(question);

            }
        }

        if (isSubject) {
            List<CmsClassificationsReqVO> classifications = content.getClassifications();
            questionList.forEach(q -> q.setClassifications(classifications));
            SpringUtil.publishEvent(new AfterQuestionSaveEvent(this, questionList, deleteIds, siteId));
        }

    }

    @Override
    public void moveTo0() {
        List<CmsQuestionDO> questionList = this.getExtendEntity();
        for (CmsQuestionDO question : questionList) {
            question.setSubjected(0);
        }
        this.getQuestionService().dao().updateBatchById(questionList);
    }

    @Override
    public String getOperatorUName() {
        return super.getOperatorUName();
    }


    // 公共字段赋值
    private void populateCommonFields(CmsQuestionDO question, int index, Long contentId, Long siteId, boolean hasMultiple, int hasSubject) {
        question.setContentId(contentId);
        question.setParentId(hasMultiple ? contentId : 0L);
        question.setSiteId(siteId);
        question.setSubjected(hasSubject);
        question.setParentSonOrder(question.getParentSonOrder() == null ? index : question.getParentSonOrder());
    }

    // 更新已有题目
    private void updateExistingQuestion(CmsQuestionDO target, CmsQuestionDO source, int index, Long contentId, boolean hasMultiple, int hasSubject) {
        target.setType(source.getType());
        target.setSourceType(source.getSourceType());
        target.setDifficulty(source.getDifficulty());
        target.setContent(source.getContent());
        target.setOptions(source.getOptions());
        target.setAnswer(source.getAnswer());
        target.setAnalysis(source.getAnalysis());
        target.setPoint(source.getPoint());
        target.setParentId(hasMultiple ? contentId : 0L);
        target.setParentSonOrder(source.getParentSonOrder() == null ? index : source.getParentSonOrder());
        target.setParentQuestion(source.getParentQuestion());
        target.setParentSonType(source.getParentSonType());
        target.setYear(source.getYear());
        target.setSubjected(hasSubject);
        target.setAiHandle(source.getAiHandle());
        this.getQuestionService().setQuestionFingerprint(target);
    }

    private boolean hasSubject(List<CmsClassificationsReqVO> classifications) {
        return classifications.stream().anyMatch(vo -> IdUtils.validate(vo.getSubjectId()));
    }

}
