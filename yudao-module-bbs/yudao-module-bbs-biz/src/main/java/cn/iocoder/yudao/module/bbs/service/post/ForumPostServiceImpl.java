package cn.iocoder.yudao.module.bbs.service.post;

import cn.iocoder.yudao.framework.ip.core.Area;
import cn.iocoder.yudao.framework.ip.core.utils.IPUtils;
import cn.iocoder.yudao.module.bbs.controller.app.post.vo.AppForumPostPageReqVO;
import cn.iocoder.yudao.module.bbs.service.topic.TopicService;
import cn.iocoder.yudao.module.member.api.favorite.MemberFavoriteApi;
import cn.iocoder.yudao.module.member.api.like.MemberLikeApi;
import cn.iocoder.yudao.module.member.enums.like.MemberLikeDataTypeEnum;
import org.apache.poi.ss.formula.functions.T;
import org.apache.tomcat.util.bcel.Const;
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

    @Resource
    private TopicService topicService;

    @Resource
    private MemberLikeApi memberLikeApi;

    @Resource
    private MemberFavoriteApi memberFavoriteApi;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createForumPost(ForumPostSaveReqVO createReqVO, String userIp) {
        // 插入
        ForumPostDO forumPost = BeanUtils.toBean(createReqVO, ForumPostDO.class);
        forumPost.setTopicId("," + String.join(",", createReqVO.getTopicIds()) + ",");
        forumPost.setMedia(String.join("###", createReqVO.getImages()));
        forumPost.setIp(userIp);

        String content = createReqVO.getContent();
        if (content.length() > 180) {
            forumPost.setSummary(content.substring(0, 180) + "..");
        } else {
            forumPost.setSummary(content + "..");
        }

        Area area = IPUtils.getArea(userIp);
        if (!"全球".equals(area.getName())) {
            forumPost.setArea(area.getName());
        }
        forumPostMapper.insert(forumPost);
        // 更新话题下的帖子数
        updateTopicPostCount(createReqVO.getTopicIds());
        // 返回
        return forumPost.getId();
    }

    public void  updateTopicPostCount(List<String> topicIds) {
        for (String id :topicIds) {
            topicService.updateTopicPostCount(Long.valueOf(id));
        }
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
        forumPostMapper.updateViewCount(id);
        return forumPostMapper.selectById(id);
    }

    @Override
    public PageResult<ForumPostDO> getForumPostPage(ForumPostPageReqVO pageReqVO) {
        return forumPostMapper.selectPage(pageReqVO);
    }

    @Override
    public PageResult<ForumPostDO> getLastPostPage(AppForumPostPageReqVO pageReqVO) {
        return forumPostMapper.selectLastPage(pageReqVO);
    }

    @Override
    public void updatePostPermission(ForumPostSaveReqVO updateReqVO) {
        // 校验存在
        validateForumPostExists(updateReqVO.getId());
        // 更新
        forumPostMapper.updateById(BeanUtils.toBean(updateReqVO, ForumPostDO.class));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long updatePostLike(Long id, Integer status) {
        // status 0 取消点赞 1 点赞
        if(status == 1){
            forumPostMapper.incrementPostLike(id);
            memberLikeApi.addLike(id, 0);
        }else{
            forumPostMapper.decrementPostLike(id);
            memberLikeApi.removeLike(id, 0);
        }

        return forumPostMapper.selectById(id).getLikeCount();
    }

    @Override
    public Long updatePostCollect(Long id, Integer status) {
        // status 0 取消点赞 1 点赞
        if(status == 1){
            forumPostMapper.incrementPostCollect(id);
            memberFavoriteApi.addFavorite(id, MemberLikeDataTypeEnum.POST.getCode());
        }else{
            forumPostMapper.decrementPostCollect(id);
            memberFavoriteApi.removeFavorite(id, MemberLikeDataTypeEnum.POST.getCode());
        }
        ForumPostDO postDO = forumPostMapper.selectById(id);
        return postDO.getCollectCount();
    }


//    =================== APP ====================


}