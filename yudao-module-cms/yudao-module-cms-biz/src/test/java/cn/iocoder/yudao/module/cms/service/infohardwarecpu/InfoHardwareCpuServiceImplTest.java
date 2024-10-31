package cn.iocoder.yudao.module.cms.service.infohardwarecpu;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;

import jakarta.annotation.Resource;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;

import cn.iocoder.yudao.module.cms.controller.admin.infohardwarecpu.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.infohardwarecpu.InfoHardwareCpuDO;
import cn.iocoder.yudao.module.cms.dal.mysql.infohardwarecpu.InfoHardwareCpuMapper;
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
 * {@link InfoHardwareCpuServiceImpl} 的单元测试类
 *
 * @author 叶福东
 */
@Import(InfoHardwareCpuServiceImpl.class)
public class InfoHardwareCpuServiceImplTest extends BaseDbUnitTest {

    @Resource
    private InfoHardwareCpuServiceImpl infoHardwareCpuService;

    @Resource
    private InfoHardwareCpuMapper infoHardwareCpuMapper;

    @Test
    public void testCreateInfoHardwareCpu_success() {
        // 准备参数
        InfoHardwareCpuSaveReqVO createReqVO = randomPojo(InfoHardwareCpuSaveReqVO.class).setId(null);

        // 调用
        Integer infoHardwareCpuId = infoHardwareCpuService.createInfoHardwareCpu(createReqVO);
        // 断言
        assertNotNull(infoHardwareCpuId);
        // 校验记录的属性是否正确
        InfoHardwareCpuDO infoHardwareCpu = infoHardwareCpuMapper.selectById(infoHardwareCpuId);
        assertPojoEquals(createReqVO, infoHardwareCpu, "id");
    }

    @Test
    public void testUpdateInfoHardwareCpu_success() {
        // mock 数据
        InfoHardwareCpuDO dbInfoHardwareCpu = randomPojo(InfoHardwareCpuDO.class);
        infoHardwareCpuMapper.insert(dbInfoHardwareCpu);// @Sql: 先插入出一条存在的数据
        // 准备参数
        InfoHardwareCpuSaveReqVO updateReqVO = randomPojo(InfoHardwareCpuSaveReqVO.class, o -> {
            o.setId(dbInfoHardwareCpu.getId()); // 设置更新的 ID
        });

        // 调用
        infoHardwareCpuService.updateInfoHardwareCpu(updateReqVO);
        // 校验是否更新正确
        InfoHardwareCpuDO infoHardwareCpu = infoHardwareCpuMapper.selectById(updateReqVO.getId()); // 获取最新的
        assertPojoEquals(updateReqVO, infoHardwareCpu);
    }

    @Test
    public void testUpdateInfoHardwareCpu_notExists() {
        // 准备参数
        InfoHardwareCpuSaveReqVO updateReqVO = randomPojo(InfoHardwareCpuSaveReqVO.class);

        // 调用, 并断言异常
        assertServiceException(() -> infoHardwareCpuService.updateInfoHardwareCpu(updateReqVO), INFO_HARDWARE_CPU_NOT_EXISTS);
    }

    @Test
    public void testDeleteInfoHardwareCpu_success() {
        // mock 数据
        InfoHardwareCpuDO dbInfoHardwareCpu = randomPojo(InfoHardwareCpuDO.class);
        infoHardwareCpuMapper.insert(dbInfoHardwareCpu);// @Sql: 先插入出一条存在的数据
        // 准备参数
        Integer id = dbInfoHardwareCpu.getId();

        // 调用
        infoHardwareCpuService.deleteInfoHardwareCpu(id);
       // 校验数据不存在了
       assertNull(infoHardwareCpuMapper.selectById(id));
    }

    @Test
    public void testDeleteInfoHardwareCpu_notExists() {
        // 准备参数
        Integer id = randomIntegerId();

        // 调用, 并断言异常
        assertServiceException(() -> infoHardwareCpuService.deleteInfoHardwareCpu(id), INFO_HARDWARE_CPU_NOT_EXISTS);
    }

    @Test
    @Disabled  // TODO 请修改 null 为需要的值，然后删除 @Disabled 注解
    public void testGetInfoHardwareCpuPage() {
       // mock 数据
       InfoHardwareCpuDO dbInfoHardwareCpu = randomPojo(InfoHardwareCpuDO.class, o -> { // 等会查询到
           o.setMId(null);
           o.setCreateTime(null);
           o.setBrand(null);
           o.setSeries(null);
           o.setMarketTime(null);
           o.setPrice(null);
           o.setScore(null);
           o.setSScore(null);
           o.setMScore(null);
           o.setMinPrice(null);
           o.setHMinPrice(null);
           o.setFrequency(null);
           o.setAFrequency(null);
           o.setCoreNum(null);
           o.setThreaNum(null);
           o.setCoreCode(null);
           o.setSlotType(null);
           o.setProcess(null);
           o.setThread(null);
           o.setVm(null);
           o.setBit64(null);
       });
       infoHardwareCpuMapper.insert(dbInfoHardwareCpu);
       // 测试 mId 不匹配
       infoHardwareCpuMapper.insert(cloneIgnoreId(dbInfoHardwareCpu, o -> o.setMId(null)));
       // 测试 createTime 不匹配
       infoHardwareCpuMapper.insert(cloneIgnoreId(dbInfoHardwareCpu, o -> o.setCreateTime(null)));
       // 测试 brand 不匹配
       infoHardwareCpuMapper.insert(cloneIgnoreId(dbInfoHardwareCpu, o -> o.setBrand(null)));
       // 测试 series 不匹配
       infoHardwareCpuMapper.insert(cloneIgnoreId(dbInfoHardwareCpu, o -> o.setSeries(null)));
       // 测试 marketTime 不匹配
       infoHardwareCpuMapper.insert(cloneIgnoreId(dbInfoHardwareCpu, o -> o.setMarketTime(null)));
       // 测试 price 不匹配
       infoHardwareCpuMapper.insert(cloneIgnoreId(dbInfoHardwareCpu, o -> o.setPrice(null)));
       // 测试 score 不匹配
       infoHardwareCpuMapper.insert(cloneIgnoreId(dbInfoHardwareCpu, o -> o.setScore(null)));
       // 测试 sScore 不匹配
       infoHardwareCpuMapper.insert(cloneIgnoreId(dbInfoHardwareCpu, o -> o.setSScore(null)));
       // 测试 mScore 不匹配
       infoHardwareCpuMapper.insert(cloneIgnoreId(dbInfoHardwareCpu, o -> o.setMScore(null)));
       // 测试 minPrice 不匹配
       infoHardwareCpuMapper.insert(cloneIgnoreId(dbInfoHardwareCpu, o -> o.setMinPrice(null)));
       // 测试 hMinPrice 不匹配
       infoHardwareCpuMapper.insert(cloneIgnoreId(dbInfoHardwareCpu, o -> o.setHMinPrice(null)));
       // 测试 frequency 不匹配
       infoHardwareCpuMapper.insert(cloneIgnoreId(dbInfoHardwareCpu, o -> o.setFrequency(null)));
       // 测试 aFrequency 不匹配
       infoHardwareCpuMapper.insert(cloneIgnoreId(dbInfoHardwareCpu, o -> o.setAFrequency(null)));
       // 测试 coreNum 不匹配
       infoHardwareCpuMapper.insert(cloneIgnoreId(dbInfoHardwareCpu, o -> o.setCoreNum(null)));
       // 测试 threaNum 不匹配
       infoHardwareCpuMapper.insert(cloneIgnoreId(dbInfoHardwareCpu, o -> o.setThreaNum(null)));
       // 测试 coreCode 不匹配
       infoHardwareCpuMapper.insert(cloneIgnoreId(dbInfoHardwareCpu, o -> o.setCoreCode(null)));
       // 测试 slotType 不匹配
       infoHardwareCpuMapper.insert(cloneIgnoreId(dbInfoHardwareCpu, o -> o.setSlotType(null)));
       // 测试 process 不匹配
       infoHardwareCpuMapper.insert(cloneIgnoreId(dbInfoHardwareCpu, o -> o.setProcess(null)));
       // 测试 thread 不匹配
       infoHardwareCpuMapper.insert(cloneIgnoreId(dbInfoHardwareCpu, o -> o.setThread(null)));
       // 测试 vm 不匹配
       infoHardwareCpuMapper.insert(cloneIgnoreId(dbInfoHardwareCpu, o -> o.setVm(null)));
       // 测试 bit64 不匹配
       infoHardwareCpuMapper.insert(cloneIgnoreId(dbInfoHardwareCpu, o -> o.setBit64(null)));
       // 准备参数
       InfoHardwareCpuPageReqVO reqVO = new InfoHardwareCpuPageReqVO();
       reqVO.setMId(null);
       reqVO.setCreateTime(buildBetweenTime(2023, 2, 1, 2023, 2, 28));
       reqVO.setBrand(null);
       reqVO.setSeries(null);
       reqVO.setMarketTime(buildBetweenTime(2023, 2, 1, 2023, 2, 28));
       reqVO.setPrice(null);
       reqVO.setScore(null);
       reqVO.setSScore(null);
       reqVO.setMScore(null);
       reqVO.setMinPrice(null);
       reqVO.setHMinPrice(null);
       reqVO.setFrequency(null);
       reqVO.setAFrequency(null);
       reqVO.setCoreNum(null);
       reqVO.setThreaNum(null);
       reqVO.setCoreCode(null);
       reqVO.setSlotType(null);
       reqVO.setProcess(null);
       reqVO.setThread(null);
       reqVO.setVm(null);
       reqVO.setBit64(null);

       // 调用
       PageResult<InfoHardwareCpuDO> pageResult = infoHardwareCpuService.getInfoHardwareCpuPage(reqVO);
       // 断言
       assertEquals(1, pageResult.getTotal());
       assertEquals(1, pageResult.getList().size());
       assertPojoEquals(dbInfoHardwareCpu, pageResult.getList().get(0));
    }

}