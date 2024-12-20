package cn.iocoder.yudao.module.member.service.favorite;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;

import jakarta.annotation.Resource;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;

import cn.iocoder.yudao.module.member.controller.admin.favorite.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.favorite.FavoriteDO;
import cn.iocoder.yudao.module.member.dal.mysql.favorite.FavoriteMapper;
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
 * {@link FavoriteServiceImpl} 的单元测试类
 *
 * @author Lilia
 */
@Import(FavoriteServiceImpl.class)
public class FavoriteServiceImplTest extends BaseDbUnitTest {

    @Resource
    private FavoriteServiceImpl favoriteService;

    @Resource
    private FavoriteMapper favoriteMapper;

    @Test
    public void testCreateFavorite_success() {
        // 准备参数
        FavoriteSaveReqVO createReqVO = randomPojo(FavoriteSaveReqVO.class).setId(null);

        // 调用
        Long favoriteId = favoriteService.createFavorite(createReqVO);
        // 断言
        assertNotNull(favoriteId);
        // 校验记录的属性是否正确
        FavoriteDO favorite = favoriteMapper.selectById(favoriteId);
        assertPojoEquals(createReqVO, favorite, "id");
    }

    @Test
    public void testUpdateFavorite_success() {
        // mock 数据
        FavoriteDO dbFavorite = randomPojo(FavoriteDO.class);
        favoriteMapper.insert(dbFavorite);// @Sql: 先插入出一条存在的数据
        // 准备参数
        FavoriteSaveReqVO updateReqVO = randomPojo(FavoriteSaveReqVO.class, o -> {
            o.setId(dbFavorite.getId()); // 设置更新的 ID
        });

        // 调用
        favoriteService.updateFavorite(updateReqVO);
        // 校验是否更新正确
        FavoriteDO favorite = favoriteMapper.selectById(updateReqVO.getId()); // 获取最新的
        assertPojoEquals(updateReqVO, favorite);
    }

    @Test
    public void testUpdateFavorite_notExists() {
        // 准备参数
        FavoriteSaveReqVO updateReqVO = randomPojo(FavoriteSaveReqVO.class);

        // 调用, 并断言异常
        assertServiceException(() -> favoriteService.updateFavorite(updateReqVO), FAVORITE_NOT_EXISTS);
    }

    @Test
    public void testDeleteFavorite_success() {
        // mock 数据
        FavoriteDO dbFavorite = randomPojo(FavoriteDO.class);
        favoriteMapper.insert(dbFavorite);// @Sql: 先插入出一条存在的数据
        // 准备参数
        Long id = dbFavorite.getId();

        // 调用
        favoriteService.deleteFavorite(id);
       // 校验数据不存在了
       assertNull(favoriteMapper.selectById(id));
    }

    @Test
    public void testDeleteFavorite_notExists() {
        // 准备参数
        Long id = randomLongId();

        // 调用, 并断言异常
        assertServiceException(() -> favoriteService.deleteFavorite(id), FAVORITE_NOT_EXISTS);
    }

    @Test
    @Disabled  // TODO 请修改 null 为需要的值，然后删除 @Disabled 注解
    public void testGetFavoritePage() {
       // mock 数据
       FavoriteDO dbFavorite = randomPojo(FavoriteDO.class, o -> { // 等会查询到
           o.setUserId(null);
           o.setType(null);
           o.setDataId(null);
           o.setCreateTime(null);
       });
       favoriteMapper.insert(dbFavorite);
       // 测试 userId 不匹配
       favoriteMapper.insert(cloneIgnoreId(dbFavorite, o -> o.setUserId(null)));
       // 测试 type 不匹配
       favoriteMapper.insert(cloneIgnoreId(dbFavorite, o -> o.setType(null)));
       // 测试 dataId 不匹配
       favoriteMapper.insert(cloneIgnoreId(dbFavorite, o -> o.setDataId(null)));
       // 测试 createTime 不匹配
       favoriteMapper.insert(cloneIgnoreId(dbFavorite, o -> o.setCreateTime(null)));
       // 准备参数
       FavoritePageReqVO reqVO = new FavoritePageReqVO();
       reqVO.setUserId(null);
       reqVO.setType(null);
       reqVO.setDataId(null);
       reqVO.setCreateTime(buildBetweenTime(2023, 2, 1, 2023, 2, 28));

       // 调用
       PageResult<FavoriteDO> pageResult = favoriteService.getFavoritePage(reqVO);
       // 断言
       assertEquals(1, pageResult.getTotal());
       assertEquals(1, pageResult.getList().size());
       assertPojoEquals(dbFavorite, pageResult.getList().get(0));
    }

}