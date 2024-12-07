package cn.iocoder.yudao.module.bbs.service.reply;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.bbs.controller.admin.reply.vo.*;
import cn.iocoder.yudao.module.bbs.dal.dataobject.reply.ReplyDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.bbs.dal.mysql.reply.ReplyMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.bbs.enums.ErrorCodeConstants.*;

/**
 * 论坛回复 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class ReplyServiceImpl implements ReplyService {

    @Resource
    private ReplyMapper replyMapper;

    @Override
    public Long createReply(ReplySaveReqVO createReqVO) {
        // 插入
        ReplyDO reply = BeanUtils.toBean(createReqVO, ReplyDO.class);
        replyMapper.insert(reply);
        // 返回
        return reply.getId();
    }

    @Override
    public void updateReply(ReplySaveReqVO updateReqVO) {
        // 校验存在
        validateReplyExists(updateReqVO.getId());
        // 更新
        ReplyDO updateObj = BeanUtils.toBean(updateReqVO, ReplyDO.class);
        replyMapper.updateById(updateObj);
    }

    @Override
    public void deleteReply(Long id) {
        // 校验存在
        validateReplyExists(id);
        // 删除
        replyMapper.deleteById(id);
    }

    private void validateReplyExists(Long id) {
        if (replyMapper.selectById(id) == null) {
            throw exception(REPLY_NOT_EXISTS);
        }
    }

    @Override
    public ReplyDO getReply(Long id) {
        return replyMapper.selectById(id);
    }

    @Override
    public PageResult<ReplyDO> getReplyPage(ReplyPageReqVO pageReqVO) {
        return replyMapper.selectPage(pageReqVO);
    }

}