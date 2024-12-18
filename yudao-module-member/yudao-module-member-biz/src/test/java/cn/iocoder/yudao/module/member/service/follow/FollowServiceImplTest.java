package cn.iocoder.yudao.module.member.service.follow;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;

import jakarta.annotation.Resource;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;

import cn.iocoder.yudao.module.member.controller.admin.follow.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.follow.FollowDO;
import cn.iocoder.yudao.module.member.dal.mysql.follow.FollowMapper;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

import jakarta.annotation.Resource;
import org.springframework.context.annotation.Import;
import java.util.*;
import java.time.LocalDateTime;

import static cn.hutool.core.util.RandomUtil.*;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.*;
import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.*;
import static cn.iocoder.yudao.framework.test.core.util.RandomUtils.*;
import static cn.iocoder.yudao.framework.common.util.date.LocalDateTimeUtils.*;
import static cn.iocoder.yudao.framework.common.util.object.ObjectUtils.*;
import static cn.iocoder.yudao.framework.common.util.date.DateUtils.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * {@link FollowServiceImpl} 的单元测试类
 *
 * @author Lilia
 */
@Import(FollowServiceImpl.class)
public class FollowServiceImplTest extends BaseDbUnitTest {

    @Resource
    private FollowServiceImpl followService;

    @Resource
    private FollowMapper followMapper;

    @Test
    public void testCreateFollow_success() {
        // 准备参数
        FollowSaveReqVO createReqVO = randomPojo(FollowSaveReqVO.class).setId(null);

        // 调用
        Long followId = followService.createFollow(createReqVO);
        // 断言
        assertNotNull(followId);
        // 校验记录的属性是否正确
        FollowDO follow = followMapper.selectById(followId);
        assertPojoEquals(createReqVO, follow, "id");
    }

    @Test
    public void testUpdateFollow_success() {
        // mock 数据
        FollowDO dbFollow = randomPojo(FollowDO.class);
        followMapper.insert(dbFollow);// @Sql: 先插入出一条存在的数据
        // 准备参数
        FollowSaveReqVO updateReqVO = randomPojo(FollowSaveReqVO.class, o -> {
            o.setId(dbFollow.getId()); // 设置更新的 ID
        });

        // 调用
        followService.updateFollow(updateReqVO);
        // 校验是否更新正确
        FollowDO follow = followMapper.selectById(updateReqVO.getId()); // 获取最新的
        assertPojoEquals(updateReqVO, follow);
    }

    @Test
    public void testUpdateFollow_notExists() {
        // 准备参数
        FollowSaveReqVO updateReqVO = randomPojo(FollowSaveReqVO.class);

        // 调用, 并断言异常
        assertServiceException(() -> followService.updateFollow(updateReqVO), FOLLOW_NOT_EXISTS);
    }

    @Test
    public void testDeleteFollow_success() {
        // mock 数据
        FollowDO dbFollow = randomPojo(FollowDO.class);
        followMapper.insert(dbFollow);// @Sql: 先插入出一条存在的数据
        // 准备参数
        Long id = dbFollow.getId();

        // 调用
        followService.deleteFollow(id);
       // 校验数据不存在了
       assertNull(followMapper.selectById(id));
    }

    @Test
    public void testDeleteFollow_notExists() {
        // 准备参数
        Long id = randomLongId();

        // 调用, 并断言异常
        assertServiceException(() -> followService.deleteFollow(id), FOLLOW_NOT_EXISTS);
    }

    @Test
    @Disabled  // TODO 请修改 null 为需要的值，然后删除 @Disabled 注解
    public void testGetFollowPage() {
       // mock 数据
       FollowDO dbFollow = randomPojo(FollowDO.class, o -> { // 等会查询到
           o.setUid(null);
           o.setTopicId(null);
           o.setMemberId(null);
           o.setType(null);
           o.setCreateTime(null);
           o.setDeletedTime(null);
       });
       followMapper.insert(dbFollow);
       // 测试 uid 不匹配
       followMapper.insert(cloneIgnoreId(dbFollow, o -> o.setUid(null)));
       // 测试 topicId 不匹配
       followMapper.insert(cloneIgnoreId(dbFollow, o -> o.setTopicId(null)));
       // 测试 memberId 不匹配
       followMapper.insert(cloneIgnoreId(dbFollow, o -> o.setMemberId(null)));
       // 测试 type 不匹配
       followMapper.insert(cloneIgnoreId(dbFollow, o -> o.setType(null)));
       // 测试 createTime 不匹配
       followMapper.insert(cloneIgnoreId(dbFollow, o -> o.setCreateTime(null)));
       // 测试 deletedTime 不匹配
       followMapper.insert(cloneIgnoreId(dbFollow, o -> o.setDeletedTime(null)));
       // 准备参数
       FollowPageReqVO reqVO = new FollowPageReqVO();
       reqVO.setUid(null);
       reqVO.setTopicId(null);
       reqVO.setMemberId(null);
       reqVO.setType(null);
       reqVO.setCreateTime(buildBetweenTime(2023, 2, 1, 2023, 2, 28));
       reqVO.setDeletedTime(buildBetweenTime(2023, 2, 1, 2023, 2, 28));

       // 调用
       PageResult<FollowDO> pageResult = followService.getFollowPage(reqVO);
       // 断言
       assertEquals(1, pageResult.getTotal());
       assertEquals(1, pageResult.getList().size());
       assertPojoEquals(dbFollow, pageResult.getList().get(0));
    }

}