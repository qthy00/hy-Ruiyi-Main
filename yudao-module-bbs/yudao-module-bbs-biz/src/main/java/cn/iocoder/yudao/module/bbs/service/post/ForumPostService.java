package cn.iocoder.yudao.module.bbs.service.post;

import java.util.*;

import cn.iocoder.yudao.module.bbs.controller.app.post.vo.AppForumPostPageReqVO;
import jakarta.validation.*;
import cn.iocoder.yudao.module.bbs.controller.admin.post.vo.*;
import cn.iocoder.yudao.module.bbs.dal.dataobject.post.ForumPostDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.checkerframework.checker.units.qual.N;

/**
 * 论坛帖子 Service 接口
 *
 * @author Lilia
 */
public interface ForumPostService {

    /**
     * 创建论坛帖子
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createForumPost(@Valid ForumPostSaveReqVO createReqVO, String userIp);

    /**
     * 更新论坛帖子
     *
     * @param updateReqVO 更新信息
     */
    void updateForumPost(@Valid ForumPostSaveReqVO updateReqVO);

    /**
     * 删除论坛帖子
     *
     * @param id 编号
     */
    void deleteForumPost(Long id);

    /**
     * 获得论坛帖子
     *
     * @param id 编号
     * @return 论坛帖子
     */
    ForumPostDO getForumPost(Long id);

    /**
     * 获得论坛帖子分页
     *
     * @param pageReqVO 分页查询
     * @return 论坛帖子分页
     */
    PageResult<ForumPostDO> getForumPostPage(ForumPostPageReqVO pageReqVO);

    PageResult<ForumPostDO> getLastPostPage(AppForumPostPageReqVO pageReqVO);

    void updatePostPermission(ForumPostSaveReqVO updateReqVO);

    Long updatePostLike(Long id, Integer status);

    Long updatePostCollect(Long id, Integer status);
}