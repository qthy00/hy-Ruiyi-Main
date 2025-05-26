package cn.iocoder.yudao.module.bbs.service.reply;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;

import jakarta.annotation.Resource;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;

import cn.iocoder.yudao.module.bbs.controller.admin.reply.vo.*;
import cn.iocoder.yudao.module.bbs.dal.dataobject.reply.ReplyDO;
import cn.iocoder.yudao.module.bbs.dal.mysql.reply.ReplyMapper;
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
 * {@link ReplyServiceImpl} 的单元测试类
 *
 * @author Lilia
 */
@Import(ReplyServiceImpl.class)
public class ReplyServiceImplTest extends BaseDbUnitTest {

    @Resource
    private ReplyServiceImpl replyService;

    @Resource
    private ReplyMapper replyMapper;

    @Test
    public void testCreateReply_success() {
        // 准备参数
        ReplySaveReqVO createReqVO = randomPojo(ReplySaveReqVO.class).setId(null);

        // 调用
        Long replyId = replyService.createReply(createReqVO, getClientIP());
        // 断言
        assertNotNull(replyId);
        // 校验记录的属性是否正确
        ReplyDO reply = replyMapper.selectById(replyId);
        assertPojoEquals(createReqVO, reply, "id");
    }

    @Test
    public void testUpdateReply_success() {
        // mock 数据
        ReplyDO dbReply = randomPojo(ReplyDO.class);
        replyMapper.insert(dbReply);// @Sql: 先插入出一条存在的数据
        // 准备参数
        ReplySaveReqVO updateReqVO = randomPojo(ReplySaveReqVO.class, o -> {
            o.setId(dbReply.getId()); // 设置更新的 ID
        });

        // 调用
        replyService.updateReply(updateReqVO);
        // 校验是否更新正确
        ReplyDO reply = replyMapper.selectById(updateReqVO.getId()); // 获取最新的
        assertPojoEquals(updateReqVO, reply);
    }

    @Test
    public void testUpdateReply_notExists() {
        // 准备参数
        ReplySaveReqVO updateReqVO = randomPojo(ReplySaveReqVO.class);

        // 调用, 并断言异常
        assertServiceException(() -> replyService.updateReply(updateReqVO), REPLY_NOT_EXISTS);
    }

    @Test
    public void testDeleteReply_success() {
        // mock 数据
        ReplyDO dbReply = randomPojo(ReplyDO.class);
        replyMapper.insert(dbReply);// @Sql: 先插入出一条存在的数据
        // 准备参数
        Long id = dbReply.getId();

        // 调用
        replyService.deleteReply(id);
       // 校验数据不存在了
       assertNull(replyMapper.selectById(id));
    }

    @Test
    public void testDeleteReply_notExists() {
        // 准备参数
        Long id = randomLongId();

        // 调用, 并断言异常
        assertServiceException(() -> replyService.deleteReply(id), REPLY_NOT_EXISTS);
    }

    @Test
    @Disabled  // TODO 请修改 null 为需要的值，然后删除 @Disabled 注解
    public void testGetReplyPage() {
       // mock 数据
       ReplyDO dbReply = randomPojo(ReplyDO.class, o -> { // 等会查询到
           o.setPid(null);
           o.setUid(null);
           o.setToUid(null);
           o.setCommentId(null);
           o.setStaff(null);
           o.setContent(null);
           o.setSort(null);
           o.setIp(null);
           o.setStatus(null);
           o.setCreateTime(null);
       });
       replyMapper.insert(dbReply);
       // 测试 pid 不匹配
       replyMapper.insert(cloneIgnoreId(dbReply, o -> o.setPid(null)));
       // 测试 uid 不匹配
       replyMapper.insert(cloneIgnoreId(dbReply, o -> o.setUid(null)));
       // 测试 toUid 不匹配
       replyMapper.insert(cloneIgnoreId(dbReply, o -> o.setToUid(null)));
       // 测试 commentId 不匹配
       replyMapper.insert(cloneIgnoreId(dbReply, o -> o.setCommentId(null)));
       // 测试 staff 不匹配
       replyMapper.insert(cloneIgnoreId(dbReply, o -> o.setStaff(null)));
       // 测试 content 不匹配
       replyMapper.insert(cloneIgnoreId(dbReply, o -> o.setContent(null)));
       // 测试 sort 不匹配
       replyMapper.insert(cloneIgnoreId(dbReply, o -> o.setSort(null)));
       // 测试 ip 不匹配
       replyMapper.insert(cloneIgnoreId(dbReply, o -> o.setIp(null)));
       // 测试 status 不匹配
       replyMapper.insert(cloneIgnoreId(dbReply, o -> o.setStatus(null)));
       // 测试 createTime 不匹配
       replyMapper.insert(cloneIgnoreId(dbReply, o -> o.setCreateTime(null)));
       // 准备参数
       ReplyPageReqVO reqVO = new ReplyPageReqVO();
       reqVO.setPid(null);
       reqVO.setUid(null);
       reqVO.setToUid(null);
       reqVO.setCommentId(null);
       reqVO.setStaff(null);
       reqVO.setContent(null);
       reqVO.setSort(null);
       reqVO.setIp(null);
       reqVO.setStatus(null);
       reqVO.setCreateTime(buildBetweenTime(2023, 2, 1, 2023, 2, 28));

       // 调用
       PageResult<ReplyDO> pageResult = replyService.getReplyPage(reqVO);
       // 断言
       assertEquals(1, pageResult.getTotal());
       assertEquals(1, pageResult.getList().size());
       assertPojoEquals(dbReply, pageResult.getList().get(0));
    }

}