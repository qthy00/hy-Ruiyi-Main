package cn.iocoder.yudao.module.cms.service.modelrecord;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;

import jakarta.annotation.Resource;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;

import cn.iocoder.yudao.module.cms.controller.admin.modelrecord.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.modelrecord.ModelRecordDO;
import cn.iocoder.yudao.module.cms.dal.mysql.modelrecord.ModelRecordMapper;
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
 * {@link ModelRecordServiceImpl} 的单元测试类
 *
 * @author 叶福东
 */
@Import(ModelRecordServiceImpl.class)
public class ModelRecordServiceImplTest extends BaseDbUnitTest {

    @Resource
    private ModelRecordServiceImpl modelRecordService;

    @Resource
    private ModelRecordMapper modelRecordMapper;

    @Test
    public void testCreateModelRecord_success() {
        // 准备参数
        ModelRecordSaveReqVO createReqVO = randomPojo(ModelRecordSaveReqVO.class).setId(null);

        // 调用
        Integer modelRecordId = modelRecordService.createModelRecord(createReqVO);
        // 断言
        assertNotNull(modelRecordId);
        // 校验记录的属性是否正确
        ModelRecordDO modelRecord = modelRecordMapper.selectById(modelRecordId);
        assertPojoEquals(createReqVO, modelRecord, "id");
    }

    @Test
    public void testUpdateModelRecord_success() {
        // mock 数据
        ModelRecordDO dbModelRecord = randomPojo(ModelRecordDO.class);
        modelRecordMapper.insert(dbModelRecord);// @Sql: 先插入出一条存在的数据
        // 准备参数
        ModelRecordSaveReqVO updateReqVO = randomPojo(ModelRecordSaveReqVO.class, o -> {
            o.setId(dbModelRecord.getId()); // 设置更新的 ID
        });

        // 调用
        modelRecordService.updateModelRecord(updateReqVO);
        // 校验是否更新正确
        ModelRecordDO modelRecord = modelRecordMapper.selectById(updateReqVO.getId()); // 获取最新的
        assertPojoEquals(updateReqVO, modelRecord);
    }

    @Test
    public void testUpdateModelRecord_notExists() {
        // 准备参数
        ModelRecordSaveReqVO updateReqVO = randomPojo(ModelRecordSaveReqVO.class);

        // 调用, 并断言异常
        assertServiceException(() -> modelRecordService.updateModelRecord(updateReqVO), MODEL_RECORD_NOT_EXISTS);
    }

    @Test
    public void testDeleteModelRecord_success() {
        // mock 数据
        ModelRecordDO dbModelRecord = randomPojo(ModelRecordDO.class);
        modelRecordMapper.insert(dbModelRecord);// @Sql: 先插入出一条存在的数据
        // 准备参数
        Integer id = dbModelRecord.getId();

        // 调用
        modelRecordService.deleteModelRecord(id);
       // 校验数据不存在了
       assertNull(modelRecordMapper.selectById(id));
    }

    @Test
    public void testDeleteModelRecord_notExists() {
        // 准备参数
        //Integer id = randomIntegerId();
        //
        //// 调用, 并断言异常
        //assertServiceException(() -> modelRecordService.deleteModelRecord(id), MODEL_RECORD_NOT_EXISTS);
    }

    @Test
    @Disabled  // TODO 请修改 null 为需要的值，然后删除 @Disabled 注解
    public void testGetModelRecordPage() {
       // mock 数据
       ModelRecordDO dbModelRecord = randomPojo(ModelRecordDO.class, o -> { // 等会查询到
           o.setType(null);
           o.setBname(null);
           o.setName(null);
           o.setStatus(null);
           o.setCreateTime(null);
           o.setDeletedTime(null);
       });
       modelRecordMapper.insert(dbModelRecord);
       // 测试 type 不匹配
       modelRecordMapper.insert(cloneIgnoreId(dbModelRecord, o -> o.setType(null)));
       // 测试 bname 不匹配
       modelRecordMapper.insert(cloneIgnoreId(dbModelRecord, o -> o.setBname(null)));
       // 测试 name 不匹配
       modelRecordMapper.insert(cloneIgnoreId(dbModelRecord, o -> o.setName(null)));
       // 测试 status 不匹配
       modelRecordMapper.insert(cloneIgnoreId(dbModelRecord, o -> o.setStatus(null)));
       // 测试 createTime 不匹配
       modelRecordMapper.insert(cloneIgnoreId(dbModelRecord, o -> o.setCreateTime(null)));
       // 测试 deletedTime 不匹配
       modelRecordMapper.insert(cloneIgnoreId(dbModelRecord, o -> o.setDeletedTime(null)));
       // 准备参数
       ModelRecordPageReqVO reqVO = new ModelRecordPageReqVO();
       reqVO.setType(null);
       reqVO.setBname(null);
       reqVO.setName(null);
       reqVO.setStatus(null);
       reqVO.setCreateTime(buildBetweenTime(2023, 2, 1, 2023, 2, 28));
       reqVO.setDeletedTime(buildBetweenTime(2023, 2, 1, 2023, 2, 28));

       // 调用
       PageResult<ModelRecordDO> pageResult = modelRecordService.getModelRecordPage(reqVO);
       // 断言
       assertEquals(1, pageResult.getTotal());
       assertEquals(1, pageResult.getList().size());
       assertPojoEquals(dbModelRecord, pageResult.getList().get(0));
    }

}