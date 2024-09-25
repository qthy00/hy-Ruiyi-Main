package cn.iocoder.yudao.module.cms.service.comment;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;

import jakarta.annotation.Resource;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;

import cn.iocoder.yudao.module.cms.controller.admin.comment.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CmsCommentDO;
import cn.iocoder.yudao.module.cms.dal.mysql.comment.CmsCommentMapper;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

import jakarta.annotation.Resource;
import org.springframework.context.annotation.Import;
import java.util.*;
import java.time.LocalDateTime;

import static cn.hutool.core.util.RandomUtil.*;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;
import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.*;
import static cn.iocoder.yudao.framework.test.core.util.RandomUtils.*;
import static cn.iocoder.yudao.framework.common.util.date.LocalDateTimeUtils.*;
import static cn.iocoder.yudao.framework.common.util.object.ObjectUtils.*;
import static cn.iocoder.yudao.framework.common.util.date.DateUtils.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * {@link CmsCommentServiceImpl} 的单元测试类
 *
 * @author 叶福东
 */
@Import(CmsCommentServiceImpl.class)
public class CmsCommentServiceImplTest extends BaseDbUnitTest {

    @Resource
    private CmsCommentServiceImpl commentService;

    @Resource
    private CmsCommentMapper commentMapper;

    @Test
    public void testCreateComment_success() {
        // 准备参数
        CmsCommentSaveReqVO createReqVO = randomPojo(CmsCommentSaveReqVO.class).setId(null);

        // 调用
        Long commentId = commentService.createComment(createReqVO);
        // 断言
        assertNotNull(commentId);
        // 校验记录的属性是否正确
        CmsCommentDO comment = commentMapper.selectById(commentId);
        assertPojoEquals(createReqVO, comment, "id");
    }

    @Test
    public void testUpdateComment_success() {
        // mock 数据
        CmsCommentDO dbComment = randomPojo(CmsCommentDO.class);
        commentMapper.insert(dbComment);// @Sql: 先插入出一条存在的数据
        // 准备参数
        CmsCommentSaveReqVO updateReqVO = randomPojo(CmsCommentSaveReqVO.class, o -> {
            o.setId(dbComment.getId()); // 设置更新的 ID
        });

        // 调用
        commentService.updateComment(updateReqVO);
        // 校验是否更新正确
        CmsCommentDO comment = commentMapper.selectById(updateReqVO.getId()); // 获取最新的
        assertPojoEquals(updateReqVO, comment);
    }

    @Test
    public void testUpdateComment_notExists() {
        // 准备参数
        CmsCommentSaveReqVO updateReqVO = randomPojo(CmsCommentSaveReqVO.class);

        // 调用, 并断言异常
        assertServiceException(() -> commentService.updateComment(updateReqVO), COMMENT_NOT_EXISTS);
    }

    @Test
    public void testDeleteComment_success() {
        // mock 数据
        CmsCommentDO dbComment = randomPojo(CmsCommentDO.class);
        commentMapper.insert(dbComment);// @Sql: 先插入出一条存在的数据
        // 准备参数
        Long id = dbComment.getId();

        // 调用
        commentService.deleteComment(id);
       // 校验数据不存在了
       assertNull(commentMapper.selectById(id));
    }

    @Test
    public void testDeleteComment_notExists() {
        // 准备参数
        Long id = randomLongId();

        // 调用, 并断言异常
        assertServiceException(() -> commentService.deleteComment(id), COMMENT_NOT_EXISTS);
    }

    @Test
    @Disabled  // TODO 请修改 null 为需要的值，然后删除 @Disabled 注解
    public void testGetCommentPage() {
       // mock 数据
       CmsCommentDO dbComment = randomPojo(CmsCommentDO.class, o -> { // 等会查询到
           o.setUserId(null);
           o.setUserNickname(null);
           o.setAnonymous(null);
           o.setVisible(null);
           o.setContent(null);
           o.setCreateTime(null);
           o.setWebId(null);
       });
       commentMapper.insert(dbComment);
       // 测试 userId 不匹配
       commentMapper.insert(cloneIgnoreId(dbComment, o -> o.setUserId(null)));
       // 测试 userNickname 不匹配
       commentMapper.insert(cloneIgnoreId(dbComment, o -> o.setUserNickname(null)));
       // 测试 anonymous 不匹配
       commentMapper.insert(cloneIgnoreId(dbComment, o -> o.setAnonymous(null)));
       // 测试 visible 不匹配
       commentMapper.insert(cloneIgnoreId(dbComment, o -> o.setVisible(null)));
       // 测试 content 不匹配
       commentMapper.insert(cloneIgnoreId(dbComment, o -> o.setContent(null)));
       // 测试 createTime 不匹配
       commentMapper.insert(cloneIgnoreId(dbComment, o -> o.setCreateTime(null)));
       // 测试 webId 不匹配
       commentMapper.insert(cloneIgnoreId(dbComment, o -> o.setWebId(null)));
       // 准备参数
       CmsCommentPageReqVO reqVO = new CmsCommentPageReqVO();
       reqVO.setUserId(null);
       reqVO.setUserNickname(null);
       reqVO.setAnonymous(null);
       reqVO.setVisible(null);
       reqVO.setContent(null);
       reqVO.setCreateTime(buildBetweenTime(2023, 2, 1, 2023, 2, 28));
       reqVO.setWebId(null);

       // 调用
       PageResult<CmsCommentDO> pageResult = commentService.getCommentPage(reqVO);
       // 断言
       assertEquals(1, pageResult.getTotal());
       assertEquals(1, pageResult.getList().size());
       assertPojoEquals(dbComment, pageResult.getList().get(0));
    }

}