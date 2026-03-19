package cn.iocoder.yudao.module.cms.service.paper;

import cn.hutool.core.collection.CollUtil;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.cms.controller.admin.paper.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.paper.CmsExamPaperQuestionDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.paper.CmsExamPaperQuestionMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.diffList;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 试卷题目关联 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsExamPaperQuestionServiceImpl implements CmsExamPaperQuestionService {

    @Resource
    private CmsExamPaperQuestionMapper examPaperQuestionMapper;

    @Override
    public Long createExamPaperQuestion(CmsExamPaperQuestionSaveReqVO createReqVO) {
        // 插入
        CmsExamPaperQuestionDO examPaperQuestion = BeanUtils.toBean(createReqVO, CmsExamPaperQuestionDO.class);
        examPaperQuestionMapper.insert(examPaperQuestion);

        // 返回
        return examPaperQuestion.getId();
    }

    @Override
    public void updateExamPaperQuestion(CmsExamPaperQuestionSaveReqVO updateReqVO) {
        // 校验存在
        validateExamPaperQuestionExists(updateReqVO.getId());
        // 更新
        CmsExamPaperQuestionDO updateObj = BeanUtils.toBean(updateReqVO, CmsExamPaperQuestionDO.class);
        examPaperQuestionMapper.updateById(updateObj);
    }

    @Override
    public void deleteExamPaperQuestion(Long id) {
        // 校验存在
        validateExamPaperQuestionExists(id);
        // 删除
        examPaperQuestionMapper.deleteById(id);
    }

    @Override
        public void deleteExamPaperQuestionListByIds(List<Long> ids) {
        // 删除
        examPaperQuestionMapper.deleteByIds(ids);
        }


    private void validateExamPaperQuestionExists(Long id) {
        if (examPaperQuestionMapper.selectById(id) == null) {
            throw exception(EXAM_PAPER_QUESTION_NOT_EXISTS);
        }
    }

    @Override
    public CmsExamPaperQuestionDO getExamPaperQuestion(Long id) {
        return examPaperQuestionMapper.selectById(id);
    }

    @Override
    public PageResult<CmsExamPaperQuestionDO> getExamPaperQuestionPage(CmsExamPaperQuestionPageReqVO pageReqVO) {
        return examPaperQuestionMapper.selectPage(pageReqVO);
    }

}