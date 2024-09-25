package cn.iocoder.yudao.module.cms.service.config;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;

import jakarta.annotation.Resource;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;

import cn.iocoder.yudao.module.cms.controller.admin.config.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.config.CmsConfigDO;
import cn.iocoder.yudao.module.cms.dal.mysql.config.CmsConfigMapper;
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
 * {@link CmsConfigServiceImpl} 的单元测试类
 *
 * @author Lilia
 */
@Import(CmsConfigServiceImpl.class)
public class CmsConfigServiceImplTest extends BaseDbUnitTest {

    @Resource
    private CmsConfigServiceImpl configService;

    @Resource
    private CmsConfigMapper configMapper;

    @Test
    public void testCreateConfig_success() {
        // 准备参数
        //CmsConfigSaveReqVO createReqVO = randomPojo(CmsConfigSaveReqVO.class).setId(null);
        //
        //// 调用
        //Integer configId = configService.createConfig(createReqVO);
        //// 断言
        //assertNotNull(configId);
        //// 校验记录的属性是否正确
        //CmsConfigDO config = configMapper.selectById(configId);
        //assertPojoEquals(createReqVO, config, "id");
    }

    @Test
    public void testUpdateConfig_success() {
        // mock 数据
        CmsConfigDO dbConfig = randomPojo(CmsConfigDO.class);
        configMapper.insert(dbConfig);// @Sql: 先插入出一条存在的数据
        // 准备参数
        CmsConfigSaveReqVO updateReqVO = randomPojo(CmsConfigSaveReqVO.class, o -> {
            o.setId(dbConfig.getId()); // 设置更新的 ID
        });

        // 调用
        configService.updateConfig(updateReqVO);
        // 校验是否更新正确
        CmsConfigDO config = configMapper.selectById(updateReqVO.getId()); // 获取最新的
        assertPojoEquals(updateReqVO, config);
    }

    @Test
    public void testUpdateConfig_notExists() {
        // 准备参数
        CmsConfigSaveReqVO updateReqVO = randomPojo(CmsConfigSaveReqVO.class);

        // 调用, 并断言异常
        assertServiceException(() -> configService.updateConfig(updateReqVO), CONFIG_NOT_EXISTS);
    }

    @Test
    public void testDeleteConfig_success() {
       // // mock 数据
       // CmsConfigDO dbConfig = randomPojo(CmsConfigDO.class);
       // configMapper.insert(dbConfig);// @Sql: 先插入出一条存在的数据
       // // 准备参数
       // Integer id = dbConfig.getId();
       //
       // // 调用
       // configService.deleteConfig(id);
       //// 校验数据不存在了
       //assertNull(configMapper.selectById(id));
    }

    @Test
    public void testDeleteConfig_notExists() {
        // 准备参数
        //Integer id = randomIntegerId();
        //
        //// 调用, 并断言异常
        //assertServiceException(() -> configService.deleteConfig(id), CONFIG_NOT_EXISTS);
    }

    @Test
    @Disabled  // TODO 请修改 null 为需要的值，然后删除 @Disabled 注解
    public void testGetConfigPage() {
       // mock 数据
       CmsConfigDO dbConfig = randomPojo(CmsConfigDO.class, o -> { // 等会查询到
           o.setSiteId(null);
           o.setShield(null);
           o.setRegister(null);
           o.setContribution(null);
           o.setWatermark(null);
           o.setDefenseAcq(null);
           o.setCommentGap(null);
           o.setSearchGap(null);
           o.setMyOrder(null);
           o.setStatus(null);
       });
       configMapper.insert(dbConfig);
       // 测试 siteId 不匹配
       configMapper.insert(cloneIgnoreId(dbConfig, o -> o.setSiteId(null)));
       // 测试 shield 不匹配
       configMapper.insert(cloneIgnoreId(dbConfig, o -> o.setShield(null)));
       // 测试 register 不匹配
       configMapper.insert(cloneIgnoreId(dbConfig, o -> o.setRegister(null)));
       // 测试 contribution 不匹配
       configMapper.insert(cloneIgnoreId(dbConfig, o -> o.setContribution(null)));
       // 测试 watermark 不匹配
       configMapper.insert(cloneIgnoreId(dbConfig, o -> o.setWatermark(null)));
       // 测试 defenseAcq 不匹配
       configMapper.insert(cloneIgnoreId(dbConfig, o -> o.setDefenseAcq(null)));
       // 测试 commentGap 不匹配
       configMapper.insert(cloneIgnoreId(dbConfig, o -> o.setCommentGap(null)));
       // 测试 searchGap 不匹配
       configMapper.insert(cloneIgnoreId(dbConfig, o -> o.setSearchGap(null)));
       // 测试 myOrder 不匹配
       configMapper.insert(cloneIgnoreId(dbConfig, o -> o.setMyOrder(null)));
       // 测试 status 不匹配
       configMapper.insert(cloneIgnoreId(dbConfig, o -> o.setStatus(null)));
       // 准备参数
       //CmsConfigPageReqVO reqVO = new CmsConfigPageReqVO();
       //reqVO.setSiteId(null);
       //reqVO.setShield(null);
       //reqVO.setRegister(null);
       //reqVO.setContribution(null);
       //reqVO.setWatermark(null);
       //reqVO.setDefenseAcq(null);
       //reqVO.setCommentGap(null);
       //reqVO.setSearchGap(null);
       //reqVO.setMyOrder(null);
       //reqVO.setStatus(null);

       // 调用
       //PageResult<CmsConfigDO> pageResult = configService.getConfigPage(reqVO);
       //// 断言
       //assertEquals(1, pageResult.getTotal());
       //assertEquals(1, pageResult.getList().size());
       //assertPojoEquals(dbConfig, pageResult.getList().get(0));
    }

}