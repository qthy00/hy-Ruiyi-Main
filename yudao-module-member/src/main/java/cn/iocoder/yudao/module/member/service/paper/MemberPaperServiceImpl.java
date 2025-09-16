package cn.iocoder.yudao.module.member.service.paper;

import cn.hutool.core.collection.CollUtil;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.member.controller.admin.paper.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.paper.MemberPaperDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.member.dal.mysql.paper.MemberPaperMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.diffList;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.*;

/**
 * 存储用户的交卷情况 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class MemberPaperServiceImpl implements MemberPaperService {

    @Resource
    private MemberPaperMapper paperMapper;

    @Override
    public Long createPaper(MemberPaperSaveReqVO createReqVO) {
        // 插入
        MemberPaperDO paper = BeanUtils.toBean(createReqVO, MemberPaperDO.class);
        paperMapper.insert(paper);

        // 返回
        return paper.getId();
    }

    @Override
    public void updatePaper(MemberPaperSaveReqVO updateReqVO) {
        // 校验存在
        validatePaperExists(updateReqVO.getId());
        // 更新
        MemberPaperDO updateObj = BeanUtils.toBean(updateReqVO, MemberPaperDO.class);
        paperMapper.updateById(updateObj);
    }

    @Override
    public void deletePaper(Long id) {
        // 校验存在
        validatePaperExists(id);
        // 删除
        paperMapper.deleteById(id);
    }

    @Override
        public void deletePaperListByIds(List<Long> ids) {
        // 删除
        paperMapper.deleteByIds(ids);
        }


    private void validatePaperExists(Long id) {
        if (paperMapper.selectById(id) == null) {
            throw exception(PAPER_NOT_EXISTS);
        }
    }

    @Override
    public MemberPaperDO getPaper(Long id) {
        return paperMapper.selectById(id);
    }

    @Override
    public PageResult<MemberPaperDO> getPaperPage(MemberPaperPageReqVO pageReqVO) {
        return paperMapper.selectPage(pageReqVO);
    }

}