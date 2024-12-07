package cn.iocoder.yudao.module.bbs.service.post;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.bbs.controller.admin.post.vo.*;
import cn.iocoder.yudao.module.bbs.dal.dataobject.post.ForumPostDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.bbs.dal.mysql.post.ForumPostMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.bbs.enums.ErrorCodeConstants.*;

/**
 * 论坛帖子 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class ForumPostServiceImpl implements ForumPostService {

    @Resource
    private ForumPostMapper forumPostMapper;

    @Override
    public Long createForumPost(ForumPostSaveReqVO createReqVO) {
        // 插入
        ForumPostDO forumPost = BeanUtils.toBean(createReqVO, ForumPostDO.class);
        forumPostMapper.insert(forumPost);
        // 返回
        return forumPost.getId();
    }

    @Override
    public void updateForumPost(ForumPostSaveReqVO updateReqVO) {
        // 校验存在
        validateForumPostExists(updateReqVO.getId());
        // 更新
        ForumPostDO updateObj = BeanUtils.toBean(updateReqVO, ForumPostDO.class);
        forumPostMapper.updateById(updateObj);
    }

    @Override
    public void deleteForumPost(Long id) {
        // 校验存在
        validateForumPostExists(id);
        // 删除
        forumPostMapper.deleteById(id);
    }

    private void validateForumPostExists(Long id) {
        if (forumPostMapper.selectById(id) == null) {
            throw exception(FORUM_POST_NOT_EXISTS);
        }
    }

    @Override
    public ForumPostDO getForumPost(Long id) {
        return forumPostMapper.selectById(id);
    }

    @Override
    public PageResult<ForumPostDO> getForumPostPage(ForumPostPageReqVO pageReqVO) {
        return forumPostMapper.selectPage(pageReqVO);
    }

}