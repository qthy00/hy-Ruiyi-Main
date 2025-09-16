package cn.iocoder.yudao.module.member.service.paper;

import cn.hutool.core.collection.CollUtil;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.member.controller.admin.paper.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.paper.MemberPaperAnswerDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.member.dal.mysql.paper.MemberPaperAnswerMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.diffList;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.*;

/**
 * 用户试卷答题 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class MemberPaperAnswerServiceImpl implements MemberPaperAnswerService {

    @Resource
    private MemberPaperAnswerMapper paperAnswerMapper;

    @Override
    public Long createPaperAnswer(MemberPaperAnswerSaveReqVO createReqVO) {
        // 插入
        MemberPaperAnswerDO paperAnswer = BeanUtils.toBean(createReqVO, MemberPaperAnswerDO.class);
        paperAnswerMapper.insert(paperAnswer);

        // 返回
        return paperAnswer.getId();
    }

    @Override
    public void updatePaperAnswer(MemberPaperAnswerSaveReqVO updateReqVO) {
        // 校验存在
        validatePaperAnswerExists(updateReqVO.getId());
        // 更新
        MemberPaperAnswerDO updateObj = BeanUtils.toBean(updateReqVO, MemberPaperAnswerDO.class);
        paperAnswerMapper.updateById(updateObj);
    }

    @Override
    public void deletePaperAnswer(Long id) {
        // 校验存在
        validatePaperAnswerExists(id);
        // 删除
        paperAnswerMapper.deleteById(id);
    }

    @Override
        public void deletePaperAnswerListByIds(List<Long> ids) {
        // 删除
        paperAnswerMapper.deleteByIds(ids);
        }


    private void validatePaperAnswerExists(Long id) {
        if (paperAnswerMapper.selectById(id) == null) {
            throw exception(PAPER_ANSWER_NOT_EXISTS);
        }
    }

    @Override
    public MemberPaperAnswerDO getPaperAnswer(Long id) {
        return paperAnswerMapper.selectById(id);
    }

    @Override
    public PageResult<MemberPaperAnswerDO> getPaperAnswerPage(MemberPaperAnswerPageReqVO pageReqVO) {
        return paperAnswerMapper.selectPage(pageReqVO);
    }

}