package cn.iocoder.yudao.module.member.service.question;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.member.controller.app.question.vo.FaqQuestionSaveReqVO;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.member.controller.admin.question.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.question.FaqQuestionDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.member.dal.mysql.question.FaqQuestionMapper;

/**
 * 用户问题反馈 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class FaqQuestionServiceImpl implements FaqQuestionService {

    @Resource
    private FaqQuestionMapper faqQuestionMapper;

    @Override
    public Long createFaqQuestion(FaqQuestionSaveReqVO createReqVO) {
        // 插入
        FaqQuestionDO faqQuestion = BeanUtils.toBean(createReqVO, FaqQuestionDO.class);
        faqQuestion.setId(IdUtils.getSnowflakeId());
        faqQuestionMapper.insert(faqQuestion);
        // 返回
        return faqQuestion.getId();
    }


    @Override
    public void updateFaqQuestion(FaqQuestionUpdateReqVO updateReqVO) {
        // 校验存在
        //validateFaqQuestionExists(updateReqVO.getId());
        // 更新
        FaqQuestionDO updateObj = BeanUtils.toBean(updateReqVO, FaqQuestionDO.class);
        faqQuestionMapper.updateById(updateObj);
    }


    @Override
    public FaqQuestionDO getFaqQuestion(Long id) {
        return faqQuestionMapper.selectById(id);
    }

    @Override
    public PageResult<FaqQuestionDO> getFaqQuestionPage(FaqQuestionPageReqVO pageReqVO) {
        return faqQuestionMapper.selectPage(pageReqVO);
    }

}