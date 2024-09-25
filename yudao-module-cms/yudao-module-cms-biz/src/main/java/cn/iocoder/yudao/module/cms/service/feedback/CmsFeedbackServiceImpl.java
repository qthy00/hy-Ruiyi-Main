package cn.iocoder.yudao.module.cms.service.feedback;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.cms.controller.admin.feedback.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.feedback.CmsFeedbackDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.feedback.CmsFeedbackMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 用户反馈 Service 实现类
 *
 * @author 叶福东
 */
@Service
@Validated
public class CmsFeedbackServiceImpl implements CmsFeedbackService {

    @Resource
    private CmsFeedbackMapper feedbackMapper;

    @Override
    public Long createFeedback(CmsFeedbackSaveReqVO createReqVO) {
        // 插入
        CmsFeedbackDO feedback = BeanUtils.toBean(createReqVO, CmsFeedbackDO.class);
        feedbackMapper.insert(feedback);
        // 返回
        return feedback.getId();
    }

    @Override
    public void updateFeedback(CmsFeedbackSaveReqVO updateReqVO) {
        // 校验存在
        validateFeedbackExists(updateReqVO.getId());
        // 更新
        CmsFeedbackDO updateObj = BeanUtils.toBean(updateReqVO, CmsFeedbackDO.class);
        feedbackMapper.updateById(updateObj);
    }

    @Override
    public void deleteFeedback(Long id) {
        // 校验存在
        validateFeedbackExists(id);
        // 删除
        feedbackMapper.deleteById(id);
    }

    private void validateFeedbackExists(Long id) {
        if (feedbackMapper.selectById(id) == null) {
            throw exception(FEEDBACK_NOT_EXISTS);
        }
    }

    @Override
    public CmsFeedbackDO getFeedback(Long id) {
        return feedbackMapper.selectById(id);
    }

    @Override
    public PageResult<CmsFeedbackDO> getFeedbackPage(CmsFeedbackPageReqVO pageReqVO) {
        return feedbackMapper.selectPage(pageReqVO);
    }

}