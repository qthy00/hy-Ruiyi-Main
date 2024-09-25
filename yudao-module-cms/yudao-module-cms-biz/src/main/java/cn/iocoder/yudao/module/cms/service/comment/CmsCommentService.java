package cn.iocoder.yudao.module.cms.service.comment;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.comment.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CmsCommentDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 用户评论 Service 接口
 *
 * @author 叶福东
 */
public interface CmsCommentService {

    /**
     * 创建用户评论
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createComment(@Valid CmsCommentSaveReqVO createReqVO);

    /**
     * 更新用户评论
     *
     * @param updateReqVO 更新信息
     */
    void updateComment(@Valid CmsCommentSaveReqVO updateReqVO);

    /**
     * 删除用户评论
     *
     * @param id 编号
     */
    void deleteComment(Long id);

    /**
     * 获得用户评论
     *
     * @param id 编号
     * @return 用户评论
     */
    CmsCommentDO getComment(Long id);

    /**
     * 获得用户评论分页
     *
     * @param pageReqVO 分页查询
     * @return 用户评论分页
     */
    PageResult<CmsCommentDO> getCommentPage(CmsCommentPageReqVO pageReqVO);

}