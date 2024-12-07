package cn.iocoder.yudao.module.bbs.service.reply;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.bbs.controller.admin.reply.vo.*;
import cn.iocoder.yudao.module.bbs.dal.dataobject.reply.ReplyDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 论坛回复 Service 接口
 *
 * @author Lilia
 */
public interface ReplyService {

    /**
     * 创建论坛回复
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createReply(@Valid ReplySaveReqVO createReqVO);

    /**
     * 更新论坛回复
     *
     * @param updateReqVO 更新信息
     */
    void updateReply(@Valid ReplySaveReqVO updateReqVO);

    /**
     * 删除论坛回复
     *
     * @param id 编号
     */
    void deleteReply(Long id);

    /**
     * 获得论坛回复
     *
     * @param id 编号
     * @return 论坛回复
     */
    ReplyDO getReply(Long id);

    /**
     * 获得论坛回复分页
     *
     * @param pageReqVO 分页查询
     * @return 论坛回复分页
     */
    PageResult<ReplyDO> getReplyPage(ReplyPageReqVO pageReqVO);

}