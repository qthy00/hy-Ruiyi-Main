package cn.iocoder.yudao.module.bbs.service.post;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;

import jakarta.annotation.Resource;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;

import cn.iocoder.yudao.module.bbs.controller.admin.post.vo.*;
import cn.iocoder.yudao.module.bbs.dal.dataobject.post.ForumPostDO;
import cn.iocoder.yudao.module.bbs.dal.mysql.post.ForumPostMapper;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

import jakarta.annotation.Resource;
import org.springframework.context.annotation.Import;
import java.util.*;
import java.time.LocalDateTime;

import static cn.hutool.core.util.RandomUtil.*;
import static cn.iocoder.yudao.module.bbs.enums.ErrorCodeConstants.*;
import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.*;
import static cn.iocoder.yudao.framework.test.core.util.RandomUtils.*;
import static cn.iocoder.yudao.framework.common.util.date.LocalDateTimeUtils.*;
import static cn.iocoder.yudao.framework.common.util.object.ObjectUtils.*;
import static cn.iocoder.yudao.framework.common.util.date.DateUtils.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * {@link ForumPostServiceImpl} 的单元测试类
 *
 * @author Lilia
 */
@Import(ForumPostServiceImpl.class)
public class ForumPostServiceImplTest extends BaseDbUnitTest {

    @Resource
    private ForumPostServiceImpl forumPostService;

    @Resource
    private ForumPostMapper forumPostMapper;

    @Test
    public void testCreateForumPost_success() {
        // 准备参数
        ForumPostSaveReqVO createReqVO = randomPojo(ForumPostSaveReqVO.class).setId(null);

        // 调用
        Long forumPostId = forumPostService.createForumPost(createReqVO);
        // 断言
        assertNotNull(forumPostId);
        // 校验记录的属性是否正确
        ForumPostDO forumPost = forumPostMapper.selectById(forumPostId);
        assertPojoEquals(createReqVO, forumPost, "id");
    }

    @Test
    public void testUpdateForumPost_success() {
        // mock 数据
        ForumPostDO dbForumPost = randomPojo(ForumPostDO.class);
        forumPostMapper.insert(dbForumPost);// @Sql: 先插入出一条存在的数据
        // 准备参数
        ForumPostSaveReqVO updateReqVO = randomPojo(ForumPostSaveReqVO.class, o -> {
            o.setId(dbForumPost.getId()); // 设置更新的 ID
        });

        // 调用
        forumPostService.updateForumPost(updateReqVO);
        // 校验是否更新正确
        ForumPostDO forumPost = forumPostMapper.selectById(updateReqVO.getId()); // 获取最新的
        assertPojoEquals(updateReqVO, forumPost);
    }

    @Test
    public void testUpdateForumPost_notExists() {
        // 准备参数
        ForumPostSaveReqVO updateReqVO = randomPojo(ForumPostSaveReqVO.class);

        // 调用, 并断言异常
        assertServiceException(() -> forumPostService.updateForumPost(updateReqVO), FORUM_POST_NOT_EXISTS);
    }

    @Test
    public void testDeleteForumPost_success() {
        // mock 数据
        ForumPostDO dbForumPost = randomPojo(ForumPostDO.class);
        forumPostMapper.insert(dbForumPost);// @Sql: 先插入出一条存在的数据
        // 准备参数
        Long id = dbForumPost.getId();

        // 调用
        forumPostService.deleteForumPost(id);
       // 校验数据不存在了
       assertNull(forumPostMapper.selectById(id));
    }

    @Test
    public void testDeleteForumPost_notExists() {
        // 准备参数
        Long id = randomLongId();

        // 调用, 并断言异常
        assertServiceException(() -> forumPostService.deleteForumPost(id), FORUM_POST_NOT_EXISTS);
    }

    @Test
    @Disabled  // TODO 请修改 null 为需要的值，然后删除 @Disabled 注解
    public void testGetForumPostPage() {
       // mock 数据
       ForumPostDO dbForumPost = randomPojo(ForumPostDO.class, o -> { // 等会查询到
           o.setUserName(null);
           o.setUid(null);
           o.setVoteId(null);
           o.setTopicId(null);
           o.setAllow(null);
           o.setEssence(null);
           o.setTop(null);
           o.setType(null);
           o.setCommentCount(null);
           o.setViewCount(null);
           o.setTitle(null);
           o.setContent(null);
           o.setIp(null);
           o.setStaff(null);
           o.setMedia(null);
           o.setStatus(null);
           o.setSummary(null);
           o.setSort(null);
           o.setRedEnvelopeId(null);
           o.setMarkdown(null);
           o.setMarkdownContent(null);
           o.setWeight(null);
           o.setAddress(null);
           o.setLongitude(null);
           o.setLatitude(null);
           o.setLastReplyTime(null);
           o.setCreateTime(null);
           o.setFavoriteCount(null);
           o.setLike(null);
           o.setDislike(null);
       });
       forumPostMapper.insert(dbForumPost);
       // 测试 userName 不匹配
       forumPostMapper.insert(cloneIgnoreId(dbForumPost, o -> o.setUserName(null)));
       // 测试 uid 不匹配
       forumPostMapper.insert(cloneIgnoreId(dbForumPost, o -> o.setUid(null)));
       // 测试 voteId 不匹配
       forumPostMapper.insert(cloneIgnoreId(dbForumPost, o -> o.setVoteId(null)));
       // 测试 topicId 不匹配
       forumPostMapper.insert(cloneIgnoreId(dbForumPost, o -> o.setTopicId(null)));
       // 测试 allow 不匹配
       forumPostMapper.insert(cloneIgnoreId(dbForumPost, o -> o.setAllow(null)));
       // 测试 essence 不匹配
       forumPostMapper.insert(cloneIgnoreId(dbForumPost, o -> o.setEssence(null)));
       // 测试 top 不匹配
       forumPostMapper.insert(cloneIgnoreId(dbForumPost, o -> o.setTop(null)));
       // 测试 type 不匹配
       forumPostMapper.insert(cloneIgnoreId(dbForumPost, o -> o.setType(null)));
       // 测试 commentCount 不匹配
       forumPostMapper.insert(cloneIgnoreId(dbForumPost, o -> o.setCommentCount(null)));
       // 测试 viewCount 不匹配
       forumPostMapper.insert(cloneIgnoreId(dbForumPost, o -> o.setViewCount(null)));
       // 测试 title 不匹配
       forumPostMapper.insert(cloneIgnoreId(dbForumPost, o -> o.setTitle(null)));
       // 测试 content 不匹配
       forumPostMapper.insert(cloneIgnoreId(dbForumPost, o -> o.setContent(null)));
       // 测试 ip 不匹配
       forumPostMapper.insert(cloneIgnoreId(dbForumPost, o -> o.setIp(null)));
       // 测试 staff 不匹配
       forumPostMapper.insert(cloneIgnoreId(dbForumPost, o -> o.setStaff(null)));
       // 测试 media 不匹配
       forumPostMapper.insert(cloneIgnoreId(dbForumPost, o -> o.setMedia(null)));
       // 测试 status 不匹配
       forumPostMapper.insert(cloneIgnoreId(dbForumPost, o -> o.setStatus(null)));
       // 测试 summary 不匹配
       forumPostMapper.insert(cloneIgnoreId(dbForumPost, o -> o.setSummary(null)));
       // 测试 sort 不匹配
       forumPostMapper.insert(cloneIgnoreId(dbForumPost, o -> o.setSort(null)));
       // 测试 redEnvelopeId 不匹配
       forumPostMapper.insert(cloneIgnoreId(dbForumPost, o -> o.setRedEnvelopeId(null)));
       // 测试 markdown 不匹配
       forumPostMapper.insert(cloneIgnoreId(dbForumPost, o -> o.setMarkdown(null)));
       // 测试 markdownContent 不匹配
       forumPostMapper.insert(cloneIgnoreId(dbForumPost, o -> o.setMarkdownContent(null)));
       // 测试 weight 不匹配
       forumPostMapper.insert(cloneIgnoreId(dbForumPost, o -> o.setWeight(null)));
       // 测试 address 不匹配
       forumPostMapper.insert(cloneIgnoreId(dbForumPost, o -> o.setAddress(null)));
       // 测试 longitude 不匹配
       forumPostMapper.insert(cloneIgnoreId(dbForumPost, o -> o.setLongitude(null)));
       // 测试 latitude 不匹配
       forumPostMapper.insert(cloneIgnoreId(dbForumPost, o -> o.setLatitude(null)));
       // 测试 lastReplyTime 不匹配
       forumPostMapper.insert(cloneIgnoreId(dbForumPost, o -> o.setLastReplyTime(null)));
       // 测试 createTime 不匹配
       forumPostMapper.insert(cloneIgnoreId(dbForumPost, o -> o.setCreateTime(null)));
       // 测试 favoriteCount 不匹配
       forumPostMapper.insert(cloneIgnoreId(dbForumPost, o -> o.setFavoriteCount(null)));
       // 测试 like 不匹配
       forumPostMapper.insert(cloneIgnoreId(dbForumPost, o -> o.setLike(null)));
       // 测试 dislike 不匹配
       forumPostMapper.insert(cloneIgnoreId(dbForumPost, o -> o.setDislike(null)));
       // 准备参数
       ForumPostPageReqVO reqVO = new ForumPostPageReqVO();
       reqVO.setUserName(null);
       reqVO.setUid(null);
       reqVO.setVoteId(null);
       reqVO.setTopicId(null);
       reqVO.setAllow(null);
       reqVO.setEssence(null);
       reqVO.setTop(null);
       reqVO.setType(null);
       reqVO.setCommentCount(null);
       reqVO.setViewCount(null);
       reqVO.setTitle(null);
       reqVO.setContent(null);
       reqVO.setIp(null);
       reqVO.setStaff(null);
       reqVO.setMedia(null);
       reqVO.setStatus(null);
       reqVO.setSummary(null);
       reqVO.setSort(null);
       reqVO.setRedEnvelopeId(null);
       reqVO.setMarkdown(null);
       reqVO.setMarkdownContent(null);
       reqVO.setWeight(null);
       reqVO.setAddress(null);
       reqVO.setLongitude(null);
       reqVO.setLatitude(null);
       reqVO.setLastReplyTime(buildBetweenTime(2023, 2, 1, 2023, 2, 28));
       reqVO.setCreateTime(buildBetweenTime(2023, 2, 1, 2023, 2, 28));
       reqVO.setFavoriteCount(null);
       reqVO.setLike(null);
       reqVO.setDislike(null);

       // 调用
       PageResult<ForumPostDO> pageResult = forumPostService.getForumPostPage(reqVO);
       // 断言
       assertEquals(1, pageResult.getTotal());
       assertEquals(1, pageResult.getList().size());
       assertPojoEquals(dbForumPost, pageResult.getList().get(0));
    }

}