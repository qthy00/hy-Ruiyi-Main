package cn.iocoder.yudao.module.member.service.expconfig;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;

import jakarta.annotation.Resource;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;

import cn.iocoder.yudao.module.member.controller.admin.expconfig.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.expconfig.ExpConfigDO;
import cn.iocoder.yudao.module.member.dal.mysql.expconfig.ExpConfigMapper;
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
 * {@link ExpConfigServiceImpl} 的单元测试类
 *
 * @author 叶福东
 */
@Import(ExpConfigServiceImpl.class)
public class ExpConfigServiceImplTest extends BaseDbUnitTest {

    @Resource
    private ExpConfigServiceImpl expConfigService;

    @Resource
    private ExpConfigMapper expConfigMapper;

    @Test
    public void testCreateExpConfig_success() {
        // 准备参数
        ExpConfigSaveReqVO createReqVO = randomPojo(ExpConfigSaveReqVO.class).setId(null);

        // 调用
        Long expConfigId = expConfigService.createExpConfig(createReqVO);
        // 断言
        assertNotNull(expConfigId);
        // 校验记录的属性是否正确
        ExpConfigDO expConfig = expConfigMapper.selectById(expConfigId);
        assertPojoEquals(createReqVO, expConfig, "id");
    }

    @Test
    public void testUpdateExpConfig_success() {
        // mock 数据
        ExpConfigDO dbExpConfig = randomPojo(ExpConfigDO.class);
        expConfigMapper.insert(dbExpConfig);// @Sql: 先插入出一条存在的数据
        // 准备参数
        ExpConfigSaveReqVO updateReqVO = randomPojo(ExpConfigSaveReqVO.class, o -> {
            o.setId(dbExpConfig.getId()); // 设置更新的 ID
        });

        // 调用
        expConfigService.updateExpConfig(updateReqVO);
        // 校验是否更新正确
        ExpConfigDO expConfig = expConfigMapper.selectById(updateReqVO.getId()); // 获取最新的
        assertPojoEquals(updateReqVO, expConfig);
    }

    @Test
    public void testUpdateExpConfig_notExists() {
        // 准备参数
        ExpConfigSaveReqVO updateReqVO = randomPojo(ExpConfigSaveReqVO.class);

        // 调用, 并断言异常
        assertServiceException(() -> expConfigService.updateExpConfig(updateReqVO), EXP_CONFIG_NOT_EXISTS);
    }

    @Test
    public void testDeleteExpConfig_success() {
        // mock 数据
        ExpConfigDO dbExpConfig = randomPojo(ExpConfigDO.class);
        expConfigMapper.insert(dbExpConfig);// @Sql: 先插入出一条存在的数据
        // 准备参数
        Long id = dbExpConfig.getId();

        // 调用
        expConfigService.deleteExpConfig(id);
       // 校验数据不存在了
       assertNull(expConfigMapper.selectById(id));
    }

    @Test
    public void testDeleteExpConfig_notExists() {
        // 准备参数
        Long id = randomLongId();

        // 调用, 并断言异常
        assertServiceException(() -> expConfigService.deleteExpConfig(id), EXP_CONFIG_NOT_EXISTS);
    }

    @Test
    @Disabled  // TODO 请修改 null 为需要的值，然后删除 @Disabled 注解
    public void testGetExpConfigPage() {
       // mock 数据
       ExpConfigDO dbExpConfig = randomPojo(ExpConfigDO.class, o -> { // 等会查询到
           o.setOpType(null);
           o.setLevelType(null);
           o.setExp(null);
           o.setDayLimit(null);
           o.setTotalLimit(null);
           o.setStatus(null);
           o.setCreateTime(null);
           o.setDeletedTime(null);
       });
       expConfigMapper.insert(dbExpConfig);
       // 测试 opType 不匹配
       expConfigMapper.insert(cloneIgnoreId(dbExpConfig, o -> o.setOpType(null)));
       // 测试 levelType 不匹配
       expConfigMapper.insert(cloneIgnoreId(dbExpConfig, o -> o.setLevelType(null)));
       // 测试 exp 不匹配
       expConfigMapper.insert(cloneIgnoreId(dbExpConfig, o -> o.setExp(null)));
       // 测试 dayLimit 不匹配
       expConfigMapper.insert(cloneIgnoreId(dbExpConfig, o -> o.setDayLimit(null)));
       // 测试 totalLimit 不匹配
       expConfigMapper.insert(cloneIgnoreId(dbExpConfig, o -> o.setTotalLimit(null)));
       // 测试 status 不匹配
       expConfigMapper.insert(cloneIgnoreId(dbExpConfig, o -> o.setStatus(null)));
       // 测试 createTime 不匹配
       expConfigMapper.insert(cloneIgnoreId(dbExpConfig, o -> o.setCreateTime(null)));
       // 测试 deletedTime 不匹配
       expConfigMapper.insert(cloneIgnoreId(dbExpConfig, o -> o.setDeletedTime(null)));
       // 准备参数
       ExpConfigPageReqVO reqVO = new ExpConfigPageReqVO();
       reqVO.setOpType(null);
       reqVO.setLevelType(null);
       reqVO.setExp(null);
       reqVO.setDayLimit(null);
       reqVO.setTotalLimit(null);
       reqVO.setStatus(null);
       reqVO.setCreateTime(buildBetweenTime(2023, 2, 1, 2023, 2, 28));
       reqVO.setDeletedTime(buildBetweenTime(2023, 2, 1, 2023, 2, 28));

       // 调用
       PageResult<ExpConfigDO> pageResult = expConfigService.getExpConfigPage(reqVO);
       // 断言
       assertEquals(1, pageResult.getTotal());
       assertEquals(1, pageResult.getList().size());
       assertPojoEquals(dbExpConfig, pageResult.getList().get(0));
    }

}