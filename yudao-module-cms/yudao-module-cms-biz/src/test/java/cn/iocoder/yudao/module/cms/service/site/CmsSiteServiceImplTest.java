package cn.iocoder.yudao.module.cms.service.site;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;

import jakarta.annotation.Resource;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;

import cn.iocoder.yudao.module.cms.controller.admin.site.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.mysql.site.CmsSiteMapper;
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
 * {@link CmsSiteServiceImpl} 的单元测试类
 *
 * @author 叶福东
 */
@Import(CmsSiteServiceImpl.class)
public class CmsSiteServiceImplTest extends BaseDbUnitTest {

    @Resource
    private CmsSiteServiceImpl siteService;

    @Resource
    private CmsSiteMapper siteMapper;

    @Test
    public void testCreateSite_success() {
        // 准备参数
        CmsSiteSaveReqVO createReqVO = randomPojo(CmsSiteSaveReqVO.class).setId(null);

        // 调用
        Long siteId = siteService.createSite(createReqVO);
        // 断言
        assertNotNull(siteId);
        // 校验记录的属性是否正确
        CmsSiteDO site = siteMapper.selectById(siteId);
        assertPojoEquals(createReqVO, site, "id");
    }

    @Test
    public void testUpdateSite_success() {
        // mock 数据
        CmsSiteDO dbSite = randomPojo(CmsSiteDO.class);
        siteMapper.insert(dbSite);// @Sql: 先插入出一条存在的数据
        // 准备参数
        CmsSiteSaveReqVO updateReqVO = randomPojo(CmsSiteSaveReqVO.class, o -> {
            o.setId(dbSite.getId()); // 设置更新的 ID
        });

        // 调用
        siteService.updateSite(updateReqVO);
        // 校验是否更新正确
        CmsSiteDO site = siteMapper.selectById(updateReqVO.getId()); // 获取最新的
        assertPojoEquals(updateReqVO, site);
    }

    @Test
    public void testUpdateSite_notExists() {
        // 准备参数
        CmsSiteSaveReqVO updateReqVO = randomPojo(CmsSiteSaveReqVO.class);

        // 调用, 并断言异常
        assertServiceException(() -> siteService.updateSite(updateReqVO), SITE_NOT_EXISTS);
    }

    @Test
    public void testDeleteSite_success() {
        // mock 数据
        CmsSiteDO dbSite = randomPojo(CmsSiteDO.class);
        siteMapper.insert(dbSite);// @Sql: 先插入出一条存在的数据
        // 准备参数
        Long id = dbSite.getId();

        // 调用
        siteService.deleteSite(id);
       // 校验数据不存在了
       assertNull(siteMapper.selectById(id));
    }

    @Test
    public void testDeleteSite_notExists() {
        // 准备参数
        Long id = randomLongId();

        // 调用, 并断言异常
        assertServiceException(() -> siteService.deleteSite(id), SITE_NOT_EXISTS);
    }

    @Test
    @Disabled  // TODO 请修改 null 为需要的值，然后删除 @Disabled 注解
    public void testGetSitePage() {
       // mock 数据
       CmsSiteDO dbSite = randomPojo(CmsSiteDO.class, o -> { // 等会查询到
           o.setName(null);
           o.setStatus(null);
           o.setCreateTime(null);
       });
       siteMapper.insert(dbSite);
       // 测试 name 不匹配
       siteMapper.insert(cloneIgnoreId(dbSite, o -> o.setName(null)));
       // 测试 status 不匹配
       siteMapper.insert(cloneIgnoreId(dbSite, o -> o.setStatus(null)));
       // 测试 createTime 不匹配
       siteMapper.insert(cloneIgnoreId(dbSite, o -> o.setCreateTime(null)));
       // 准备参数
       CmsSitePageReqVO reqVO = new CmsSitePageReqVO();
       reqVO.setName(null);
       reqVO.setStatus(null);
       reqVO.setCreateTime(buildBetweenTime(2023, 2, 1, 2023, 2, 28));

       // 调用
       PageResult<CmsSiteDO> pageResult = siteService.getSitePage(reqVO);
       // 断言
       assertEquals(1, pageResult.getTotal());
       assertEquals(1, pageResult.getList().size());
       assertPojoEquals(dbSite, pageResult.getList().get(0));
    }

}