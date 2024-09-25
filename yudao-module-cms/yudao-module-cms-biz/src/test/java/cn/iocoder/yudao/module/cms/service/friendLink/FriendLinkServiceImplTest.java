package cn.iocoder.yudao.module.cms.service.friendLink;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;

import jakarta.annotation.Resource;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;

import cn.iocoder.yudao.module.cms.controller.admin.friendLink.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.friendLink.FriendLinkDO;
import cn.iocoder.yudao.module.cms.dal.mysql.friendLink.FriendLinkMapper;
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
 * {@link FriendLinkServiceImpl} 的单元测试类
 *
 * @author 叶福东
 */
@Import(FriendLinkServiceImpl.class)
public class FriendLinkServiceImplTest extends BaseDbUnitTest {

    @Resource
    private FriendLinkServiceImpl friendLinkService;

    @Resource
    private FriendLinkMapper friendLinkMapper;

    @Test
    public void testCreateFriendLink_success() {
        // 准备参数
        FriendLinkSaveReqVO createReqVO = randomPojo(FriendLinkSaveReqVO.class).setId(null);

        // 调用
        Long friendLinkId = friendLinkService.createFriendLink(createReqVO);
        // 断言
        assertNotNull(friendLinkId);
        // 校验记录的属性是否正确
        FriendLinkDO friendLink = friendLinkMapper.selectById(friendLinkId);
        assertPojoEquals(createReqVO, friendLink, "id");
    }

    @Test
    public void testUpdateFriendLink_success() {
        // mock 数据
        FriendLinkDO dbFriendLink = randomPojo(FriendLinkDO.class);
        friendLinkMapper.insert(dbFriendLink);// @Sql: 先插入出一条存在的数据
        // 准备参数
        FriendLinkSaveReqVO updateReqVO = randomPojo(FriendLinkSaveReqVO.class, o -> {
            o.setId(dbFriendLink.getId()); // 设置更新的 ID
        });

        // 调用
        friendLinkService.updateFriendLink(updateReqVO);
        // 校验是否更新正确
        FriendLinkDO friendLink = friendLinkMapper.selectById(updateReqVO.getId()); // 获取最新的
        assertPojoEquals(updateReqVO, friendLink);
    }

    @Test
    public void testUpdateFriendLink_notExists() {
        // 准备参数
        FriendLinkSaveReqVO updateReqVO = randomPojo(FriendLinkSaveReqVO.class);

        // 调用, 并断言异常
        assertServiceException(() -> friendLinkService.updateFriendLink(updateReqVO), FRIEND_LINK_NOT_EXISTS);
    }

    @Test
    public void testDeleteFriendLink_success() {
        // mock 数据
        FriendLinkDO dbFriendLink = randomPojo(FriendLinkDO.class);
        friendLinkMapper.insert(dbFriendLink);// @Sql: 先插入出一条存在的数据
        // 准备参数
        Long id = dbFriendLink.getId();

        // 调用
        friendLinkService.deleteFriendLink(id);
       // 校验数据不存在了
       assertNull(friendLinkMapper.selectById(id));
    }

    @Test
    public void testDeleteFriendLink_notExists() {
        // 准备参数
        Long id = randomLongId();

        // 调用, 并断言异常
        assertServiceException(() -> friendLinkService.deleteFriendLink(id), FRIEND_LINK_NOT_EXISTS);
    }

    @Test
    @Disabled  // TODO 请修改 null 为需要的值，然后删除 @Disabled 注解
    public void testGetFriendLinkPage() {
       // mock 数据
       FriendLinkDO dbFriendLink = randomPojo(FriendLinkDO.class, o -> { // 等会查询到
           o.setName(null);
           o.setIntroduce(null);
           o.setExpirationTime(null);
           o.setStatus(null);
       });
       friendLinkMapper.insert(dbFriendLink);
       // 测试 name 不匹配
       friendLinkMapper.insert(cloneIgnoreId(dbFriendLink, o -> o.setName(null)));
       // 测试 introduce 不匹配
       friendLinkMapper.insert(cloneIgnoreId(dbFriendLink, o -> o.setIntroduce(null)));
       // 测试 expirationTime 不匹配
       friendLinkMapper.insert(cloneIgnoreId(dbFriendLink, o -> o.setExpirationTime(null)));
       // 测试 status 不匹配
       friendLinkMapper.insert(cloneIgnoreId(dbFriendLink, o -> o.setStatus(null)));
       // 准备参数
       FriendLinkPageReqVO reqVO = new FriendLinkPageReqVO();
       reqVO.setName(null);
       reqVO.setIntroduce(null);
       reqVO.setExpirationTime(buildBetweenTime(2023, 2, 1, 2023, 2, 28));
       reqVO.setStatus(null);

       // 调用
       PageResult<FriendLinkDO> pageResult = friendLinkService.getFriendLinkPage(reqVO);
       // 断言
       assertEquals(1, pageResult.getTotal());
       assertEquals(1, pageResult.getList().size());
       assertPojoEquals(dbFriendLink, pageResult.getList().get(0));
    }

}