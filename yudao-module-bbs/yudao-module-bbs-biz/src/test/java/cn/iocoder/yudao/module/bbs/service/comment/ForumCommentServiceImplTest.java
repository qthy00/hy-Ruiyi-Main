package cn.iocoder.yudao.module.bbs.service.comment;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;

import jakarta.annotation.Resource;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;

import cn.iocoder.yudao.module.bbs.controller.admin.comment.vo.*;
import cn.iocoder.yudao.module.bbs.dal.dataobject.comment.ForumCommentDO;
import cn.iocoder.yudao.module.bbs.dal.mysql.comment.ForumCommentMapper;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

import jakarta.annotation.Resource;
import org.springframework.context.annotation.Import;
import java.util.*;
import java.time.LocalDateTime;

import static cn.hutool.core.util.RandomUtil.*;
import static cn.iocoder.yudao.framework.common.util.servlet.ServletUtils.getClientIP;
import static cn.iocoder.yudao.module.bbs.enums.ErrorCodeConstants.*;
import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.*;
import static cn.iocoder.yudao.framework.test.core.util.RandomUtils.*;
import static cn.iocoder.yudao.framework.common.util.date.LocalDateTimeUtils.*;
import static cn.iocoder.yudao.framework.common.util.object.ObjectUtils.*;
import static cn.iocoder.yudao.framework.common.util.date.DateUtils.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * {@link ForumCommentServiceImpl} 的单元测试类
 *
 * @author Lilia
 */
@Import(ForumCommentServiceImpl.class)
public class ForumCommentServiceImplTest extends BaseDbUnitTest {

    @Resource
    private ForumCommentServiceImpl forumCommentService;

    @Resource
    private ForumCommentMapper forumCommentMapper;

    @Test
    public void testCreateForumComment_success() {
        // 准备参数
        ForumCommentSaveReqVO createReqVO = randomPojo(ForumCommentSaveReqVO.class).setId(null);

        // 调用
        Long forumCommentId = forumCommentService.createForumComment(createReqVO, getClientIP());
        // 断言
        assertNotNull(forumCommentId);
        // 校验记录的属性是否正确
        ForumCommentDO forumComment = forumCommentMapper.selectById(forumCommentId);
        assertPojoEquals(createReqVO, forumComment, "id");
    }

    @Test
    public void testUpdateForumComment_success() {
        // mock 数据
        ForumCommentDO dbForumComment = randomPojo(ForumCommentDO.class);
        forumCommentMapper.insert(dbForumComment);// @Sql: 先插入出一条存在的数据
        // 准备参数
        ForumCommentSaveReqVO updateReqVO = randomPojo(ForumCommentSaveReqVO.class, o -> {
            o.setId(dbForumComment.getId()); // 设置更新的 ID
        });

        // 调用
        forumCommentService.updateForumComment(updateReqVO);
        // 校验是否更新正确
        ForumCommentDO forumComment = forumCommentMapper.selectById(updateReqVO.getId()); // 获取最新的
        assertPojoEquals(updateReqVO, forumComment);
    }

    @Test
    public void testUpdateForumComment_notExists() {
        // 准备参数
        ForumCommentSaveReqVO updateReqVO = randomPojo(ForumCommentSaveReqVO.class);

        // 调用, 并断言异常
        assertServiceException(() -> forumCommentService.updateForumComment(updateReqVO), FORUM_COMMENT_NOT_EXISTS);
    }

    @Test
    public void testDeleteForumComment_success() {
        // mock 数据
        ForumCommentDO dbForumComment = randomPojo(ForumCommentDO.class);
        forumCommentMapper.insert(dbForumComment);// @Sql: 先插入出一条存在的数据
        // 准备参数
        Long id = dbForumComment.getId();

        // 调用
        forumCommentService.deleteForumComment(id);
       // 校验数据不存在了
       assertNull(forumCommentMapper.selectById(id));
    }

    @Test
    public void testDeleteForumComment_notExists() {
        // 准备参数
        Long id = randomLongId();

        // 调用, 并断言异常
        assertServiceException(() -> forumCommentService.deleteForumComment(id), FORUM_COMMENT_NOT_EXISTS);
    }

    @Test
    @Disabled  // TODO 请修改 null 为需要的值，然后删除 @Disabled 注解
    public void testGetForumCommentPage() {
       // mock 数据
       ForumCommentDO dbForumComment = randomPojo(ForumCommentDO.class, o -> { // 等会查询到
           o.setUid(null);
           o.setPostId(null);
           o.setStaff(null);
           o.setContent(null);
           o.setSort(null);
           o.setIp(null);
           o.setStatus(null);
           o.setCreateTime(null);
       });
       forumCommentMapper.insert(dbForumComment);
       // 测试 uid 不匹配
       forumCommentMapper.insert(cloneIgnoreId(dbForumComment, o -> o.setUid(null)));
       // 测试 postId 不匹配
       forumCommentMapper.insert(cloneIgnoreId(dbForumComment, o -> o.setPostId(null)));
       // 测试 staff 不匹配
       forumCommentMapper.insert(cloneIgnoreId(dbForumComment, o -> o.setStaff(null)));
       // 测试 content 不匹配
       forumCommentMapper.insert(cloneIgnoreId(dbForumComment, o -> o.setContent(null)));
       // 测试 sort 不匹配
       forumCommentMapper.insert(cloneIgnoreId(dbForumComment, o -> o.setSort(null)));
       // 测试 ip 不匹配
       forumCommentMapper.insert(cloneIgnoreId(dbForumComment, o -> o.setIp(null)));
       // 测试 status 不匹配
       forumCommentMapper.insert(cloneIgnoreId(dbForumComment, o -> o.setStatus(null)));
       // 测试 createTime 不匹配
       forumCommentMapper.insert(cloneIgnoreId(dbForumComment, o -> o.setCreateTime(null)));
       // 准备参数
       ForumCommentPageReqVO reqVO = new ForumCommentPageReqVO();
       reqVO.setUid(null);
       reqVO.setPostId(null);
       reqVO.setStaff(null);
       reqVO.setContent(null);
       reqVO.setSort(null);
       reqVO.setIp(null);
       reqVO.setStatus(null);
       reqVO.setCreateTime(buildBetweenTime(2023, 2, 1, 2023, 2, 28));

       // 调用
       PageResult<ForumCommentDO> pageResult = forumCommentService.getForumCommentPage(reqVO);
       // 断言
       assertEquals(1, pageResult.getTotal());
       assertEquals(1, pageResult.getList().size());
       assertPojoEquals(dbForumComment, pageResult.getList().get(0));
    }

}