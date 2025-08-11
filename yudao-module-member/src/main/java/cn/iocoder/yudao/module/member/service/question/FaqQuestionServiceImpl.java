package cn.iocoder.yudao.module.member.service.question;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.cms.api.faq.CmsFaqApi;
import cn.iocoder.yudao.module.cms.api.faq.dto.CmsFaqSaveDTO;
import cn.iocoder.yudao.module.member.controller.app.question.vo.FaqQuestionSaveReqVO;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.member.controller.admin.question.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.question.FaqQuestionDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.member.dal.mysql.question.FaqQuestionMapper;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.MEMBER_FAQ_QUESTION_NOT_EXISTS;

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
    @Resource
    private CmsFaqApi cmsFaqApi;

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
    @Transactional(rollbackFor = Exception.class)
    public void updateFaqQuestion(FaqQuestionUpdateReqVO updateReqVO) {
        // 校验存在
        FaqQuestionDO faqQuestion = getFaqQuestion(updateReqVO.getId());
        faqQuestion.setRepliedAt(LocalDateTime.now());
        faqQuestion.setRepliedBy(updateReqVO.getRepliedBy());
        faqQuestion.setReply(updateReqVO.getReply());
        faqQuestion.setIsPublic(updateReqVO.getIsPublic());
        if(!updateReqVO.getReply().isEmpty()){
            faqQuestion.setStatus(1);
        }
        // 更新
        faqQuestionMapper.updateById(faqQuestion);

        if(!updateReqVO.getReply().isEmpty() && updateReqVO.getIsPublic()){
            CmsFaqSaveDTO saveDTO = new CmsFaqSaveDTO();
            saveDTO.setSiteId(faqQuestion.getSiteId());
            saveDTO.setQuestion(faqQuestion.getQuestion());
            saveDTO.setAnswer(faqQuestion.getReply());
            saveDTO.setCategory(faqQuestion.getCategory());
            cmsFaqApi.createFaqQuestion(saveDTO);
        }
    }


    @Override
    public FaqQuestionDO getFaqQuestion(Long id) {
        FaqQuestionDO faqQuestionDO = faqQuestionMapper.selectById(id);
        if (faqQuestionDO == null) {
            throw exception(MEMBER_FAQ_QUESTION_NOT_EXISTS);
        }
        return faqQuestionDO;
    }

    @Override
    public PageResult<FaqQuestionDO> getFaqQuestionPage(FaqQuestionPageReqVO pageReqVO) {
        return faqQuestionMapper.selectPage(pageReqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFaqQuestionPublicStatus(FaqQuestionUpdatePublicReqVO updateReqVO) {
        FaqQuestionDO faqQuestion = getFaqQuestion(updateReqVO.getId());
        faqQuestion.setIsPublic(updateReqVO.getIsPublic());
        faqQuestionMapper.updateById(faqQuestion);

        if(updateReqVO.getIsPublic()){
            CmsFaqSaveDTO saveDTO = new CmsFaqSaveDTO();
            saveDTO.setSiteId(faqQuestion.getSiteId());
            saveDTO.setQuestion(faqQuestion.getQuestion());
            saveDTO.setAnswer(faqQuestion.getReply());
            saveDTO.setCategory(faqQuestion.getCategory());
            cmsFaqApi.createFaqQuestion(saveDTO);
        }else{
            cmsFaqApi.deleteFaqQuestion(faqQuestion.getSiteId(), faqQuestion.getQuestion(), faqQuestion.getCategory());
        }
    }

}