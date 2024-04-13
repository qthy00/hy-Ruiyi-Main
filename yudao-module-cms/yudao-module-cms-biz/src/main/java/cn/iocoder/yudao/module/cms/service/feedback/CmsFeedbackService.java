package cn.iocoder.yudao.module.cms.service.feedback;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.feedback.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.feedback.CmsFeedbackDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 用户反馈 Service 接口
 *
 * @author 叶福东
 */
public interface CmsFeedbackService {

    /**
     * 创建用户反馈
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createFeedback(@Valid CmsFeedbackSaveReqVO createReqVO);

    /**
     * 更新用户反馈
     *
     * @param updateReqVO 更新信息
     */
    void updateFeedback(@Valid CmsFeedbackSaveReqVO updateReqVO);

    /**
     * 删除用户反馈
     *
     * @param id 编号
     */
    void deleteFeedback(Long id);

    /**
     * 获得用户反馈
     *
     * @param id 编号
     * @return 用户反馈
     */
    CmsFeedbackDO getFeedback(Long id);

    /**
     * 获得用户反馈分页
     *
     * @param pageReqVO 分页查询
     * @return 用户反馈分页
     */
    PageResult<CmsFeedbackDO> getFeedbackPage(CmsFeedbackPageReqVO pageReqVO);

}