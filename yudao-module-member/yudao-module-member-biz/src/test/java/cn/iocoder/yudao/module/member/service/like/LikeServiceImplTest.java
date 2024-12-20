package cn.iocoder.yudao.module.member.service.like;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;

import jakarta.annotation.Resource;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;

import cn.iocoder.yudao.module.member.controller.admin.like.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.like.LikeDO;
import cn.iocoder.yudao.module.member.dal.mysql.like.LikeMapper;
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
 * {@link LikeServiceImpl} 的单元测试类
 *
 * @author Lilia
 */
@Import(LikeServiceImpl.class)
public class LikeServiceImplTest extends BaseDbUnitTest {

    @Resource
    private LikeServiceImpl likeService;

    @Resource
    private LikeMapper likeMapper;

    @Test
    public void testCreateLike_success() {
        // 准备参数
        LikeSaveReqVO createReqVO = randomPojo(LikeSaveReqVO.class).setId(null);

        // 调用
        Long likeId = likeService.createLike(createReqVO);
        // 断言
        assertNotNull(likeId);
        // 校验记录的属性是否正确
        LikeDO like = likeMapper.selectById(likeId);
        assertPojoEquals(createReqVO, like, "id");
    }

    @Test
    public void testUpdateLike_success() {
        // mock 数据
        LikeDO dbLike = randomPojo(LikeDO.class);
        likeMapper.insert(dbLike);// @Sql: 先插入出一条存在的数据
        // 准备参数
        LikeSaveReqVO updateReqVO = randomPojo(LikeSaveReqVO.class, o -> {
            o.setId(dbLike.getId()); // 设置更新的 ID
        });

        // 调用
        likeService.updateLike(updateReqVO);
        // 校验是否更新正确
        LikeDO like = likeMapper.selectById(updateReqVO.getId()); // 获取最新的
        assertPojoEquals(updateReqVO, like);
    }

    @Test
    public void testUpdateLike_notExists() {
        // 准备参数
        LikeSaveReqVO updateReqVO = randomPojo(LikeSaveReqVO.class);

        // 调用, 并断言异常
        assertServiceException(() -> likeService.updateLike(updateReqVO), LIKE_NOT_EXISTS);
    }

    @Test
    public void testDeleteLike_success() {
        // mock 数据
        LikeDO dbLike = randomPojo(LikeDO.class);
        likeMapper.insert(dbLike);// @Sql: 先插入出一条存在的数据
        // 准备参数
        Long id = dbLike.getId();

        // 调用
        likeService.deleteLike(id);
       // 校验数据不存在了
       assertNull(likeMapper.selectById(id));
    }

    @Test
    public void testDeleteLike_notExists() {
        // 准备参数
        Long id = randomLongId();

        // 调用, 并断言异常
        assertServiceException(() -> likeService.deleteLike(id), LIKE_NOT_EXISTS);
    }

    @Test
    @Disabled  // TODO 请修改 null 为需要的值，然后删除 @Disabled 注解
    public void testGetLikePage() {
       // mock 数据
       LikeDO dbLike = randomPojo(LikeDO.class, o -> { // 等会查询到
           o.setUserId(null);
           o.setType(null);
           o.setDataId(null);
           o.setCreateTime(null);
       });
       likeMapper.insert(dbLike);
       // 测试 userId 不匹配
       likeMapper.insert(cloneIgnoreId(dbLike, o -> o.setUserId(null)));
       // 测试 type 不匹配
       likeMapper.insert(cloneIgnoreId(dbLike, o -> o.setType(null)));
       // 测试 dataId 不匹配
       likeMapper.insert(cloneIgnoreId(dbLike, o -> o.setDataId(null)));
       // 测试 createTime 不匹配
       likeMapper.insert(cloneIgnoreId(dbLike, o -> o.setCreateTime(null)));
       // 准备参数
       LikePageReqVO reqVO = new LikePageReqVO();
       reqVO.setUserId(null);
       reqVO.setType(null);
       reqVO.setDataId(null);
       reqVO.setCreateTime(buildBetweenTime(2023, 2, 1, 2023, 2, 28));

       // 调用
       PageResult<LikeDO> pageResult = likeService.getLikePage(reqVO);
       // 断言
       assertEquals(1, pageResult.getTotal());
       assertEquals(1, pageResult.getList().size());
       assertPojoEquals(dbLike, pageResult.getList().get(0));
    }

}