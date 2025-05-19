package cn.iocoder.yudao.module.member.service.question;

import cn.iocoder.yudao.module.member.controller.app.question.vo.FaqQuestionSaveReqVO;
import jakarta.validation.*;
import cn.iocoder.yudao.module.member.controller.admin.question.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.question.FaqQuestionDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

/**
 * 用户问题反馈 Service 接口
 *
 * @author Lilia
 */
public interface FaqQuestionService {

    /**
     * 创建用户问题反馈
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createFaqQuestion(@Valid FaqQuestionSaveReqVO createReqVO);

    /**
     * 更新用户问题反馈
     *
     * @param updateReqVO 更新信息
     */
    void updateFaqQuestion(@Valid FaqQuestionUpdateReqVO updateReqVO);


    /**
     * 获得用户问题反馈
     *
     * @param id 编号
     * @return 用户问题反馈
     */
    FaqQuestionDO getFaqQuestion(Long id);

    /**
     * 获得用户问题反馈分页
     *
     * @param pageReqVO 分页查询
     * @return 用户问题反馈分页
     */
    PageResult<FaqQuestionDO> getFaqQuestionPage(FaqQuestionPageReqVO pageReqVO);

    void updateFaqQuestionPublicStatus(@Valid FaqQuestionUpdatePublicReqVO updateReqVO);
}