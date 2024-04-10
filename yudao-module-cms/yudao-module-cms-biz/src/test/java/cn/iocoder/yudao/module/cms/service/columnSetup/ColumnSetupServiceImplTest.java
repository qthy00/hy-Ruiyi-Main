package cn.iocoder.yudao.module.cms.service.columnSetup;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;

import jakarta.annotation.Resource;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;

import cn.iocoder.yudao.module.cms.controller.admin.columnSetup.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.columnSetup.ColumnSetupDO;
import cn.iocoder.yudao.module.cms.dal.mysql.columnSetup.ColumnSetupMapper;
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
 * {@link ColumnSetupServiceImpl} 的单元测试类
 *
 * @author 叶福东
 */
@Import(ColumnSetupServiceImpl.class)
public class ColumnSetupServiceImplTest extends BaseDbUnitTest {

    @Resource
    private ColumnSetupServiceImpl columnSetupService;

    @Resource
    private ColumnSetupMapper columnSetupMapper;

    @Test
    public void testCreateColumnSetup_success() {
        // 准备参数
        ColumnSetupSaveReqVO createReqVO = randomPojo(ColumnSetupSaveReqVO.class).setId(null);

        // 调用
        Integer columnSetupId = columnSetupService.createColumnSetup(createReqVO);
        // 断言
        assertNotNull(columnSetupId);
        // 校验记录的属性是否正确
        ColumnSetupDO columnSetup = columnSetupMapper.selectById(columnSetupId);
        assertPojoEquals(createReqVO, columnSetup, "id");
    }

    @Test
    public void testUpdateColumnSetup_success() {
        // mock 数据
        ColumnSetupDO dbColumnSetup = randomPojo(ColumnSetupDO.class);
        columnSetupMapper.insert(dbColumnSetup);// @Sql: 先插入出一条存在的数据
        // 准备参数
        ColumnSetupSaveReqVO updateReqVO = randomPojo(ColumnSetupSaveReqVO.class, o -> {
            o.setId(dbColumnSetup.getId()); // 设置更新的 ID
        });

        // 调用
        columnSetupService.updateColumnSetup(updateReqVO);
        // 校验是否更新正确
        ColumnSetupDO columnSetup = columnSetupMapper.selectById(updateReqVO.getId()); // 获取最新的
        assertPojoEquals(updateReqVO, columnSetup);
    }

    @Test
    public void testUpdateColumnSetup_notExists() {
        // 准备参数
        ColumnSetupSaveReqVO updateReqVO = randomPojo(ColumnSetupSaveReqVO.class);

        // 调用, 并断言异常
        assertServiceException(() -> columnSetupService.updateColumnSetup(updateReqVO), COLUMN_SETUP_NOT_EXISTS);
    }

    @Test
    public void testDeleteColumnSetup_success() {
        // mock 数据
        ColumnSetupDO dbColumnSetup = randomPojo(ColumnSetupDO.class);
        columnSetupMapper.insert(dbColumnSetup);// @Sql: 先插入出一条存在的数据
        // 准备参数
        Integer id = dbColumnSetup.getId();

        // 调用
        columnSetupService.deleteColumnSetup(id);
       // 校验数据不存在了
       assertNull(columnSetupMapper.selectById(id));
    }

    @Test
    public void testDeleteColumnSetup_notExists() {
        // 准备参数
        //Integer id = randomIntegerId();
        //
        //// 调用, 并断言异常
        //assertServiceException(() -> columnSetupService.deleteColumnSetup(id), COLUMN_SETUP_NOT_EXISTS);
    }

    @Test
    @Disabled  // TODO 请修改 null 为需要的值，然后删除 @Disabled 注解
    public void testGetColumnSetupPage() {
       // mock 数据
       ColumnSetupDO dbColumnSetup = randomPojo(ColumnSetupDO.class, o -> { // 等会查询到
           o.setClassName(null);
           o.setClassImage(null);
           o.setIntroduction(null);
           o.setClassPageKey(null);
           o.setModelId(null);
           o.setListTempId(null);
           o.setContentTempId(null);
           o.setOnclick(null);
           o.setClassUrl(null);
           o.setMaxNum(null);
           o.setMyOrder(null);
           o.setIsOpenComment(null);
           o.setIsOpenContribute(null);
           o.setStatus(null);
           o.setCreator(null);
           o.setCreateTime(null);
           o.setUpdater(null);
           o.setUpdateTime(null);
           o.setParentId(null);
           o.setParentList(null);
           o.setSonList(null);
           o.setIsChecked(null);
           o.setClassAliasName(null);
       });
       columnSetupMapper.insert(dbColumnSetup);
       // 测试 className 不匹配
       columnSetupMapper.insert(cloneIgnoreId(dbColumnSetup, o -> o.setClassName(null)));
       // 测试 classImage 不匹配
       columnSetupMapper.insert(cloneIgnoreId(dbColumnSetup, o -> o.setClassImage(null)));
       // 测试 introduction 不匹配
       columnSetupMapper.insert(cloneIgnoreId(dbColumnSetup, o -> o.setIntroduction(null)));
       // 测试 classPageKey 不匹配
       columnSetupMapper.insert(cloneIgnoreId(dbColumnSetup, o -> o.setClassPageKey(null)));
       // 测试 modelId 不匹配
       columnSetupMapper.insert(cloneIgnoreId(dbColumnSetup, o -> o.setModelId(null)));
       // 测试 listTempId 不匹配
       columnSetupMapper.insert(cloneIgnoreId(dbColumnSetup, o -> o.setListTempId(null)));
       // 测试 contentTempId 不匹配
       columnSetupMapper.insert(cloneIgnoreId(dbColumnSetup, o -> o.setContentTempId(null)));
       // 测试 onclick 不匹配
       columnSetupMapper.insert(cloneIgnoreId(dbColumnSetup, o -> o.setOnclick(null)));
       // 测试 classUrl 不匹配
       columnSetupMapper.insert(cloneIgnoreId(dbColumnSetup, o -> o.setClassUrl(null)));
       // 测试 maxNum 不匹配
       columnSetupMapper.insert(cloneIgnoreId(dbColumnSetup, o -> o.setMaxNum(null)));
       // 测试 myOrder 不匹配
       columnSetupMapper.insert(cloneIgnoreId(dbColumnSetup, o -> o.setMyOrder(null)));
       // 测试 isOpenComment 不匹配
       columnSetupMapper.insert(cloneIgnoreId(dbColumnSetup, o -> o.setIsOpenComment(null)));
       // 测试 isOpenContribute 不匹配
       columnSetupMapper.insert(cloneIgnoreId(dbColumnSetup, o -> o.setIsOpenContribute(null)));
       // 测试 status 不匹配
       columnSetupMapper.insert(cloneIgnoreId(dbColumnSetup, o -> o.setStatus(null)));
       // 测试 creator 不匹配
       columnSetupMapper.insert(cloneIgnoreId(dbColumnSetup, o -> o.setCreator(null)));
       // 测试 createTime 不匹配
       columnSetupMapper.insert(cloneIgnoreId(dbColumnSetup, o -> o.setCreateTime(null)));
       // 测试 updater 不匹配
       columnSetupMapper.insert(cloneIgnoreId(dbColumnSetup, o -> o.setUpdater(null)));
       // 测试 updateTime 不匹配
       columnSetupMapper.insert(cloneIgnoreId(dbColumnSetup, o -> o.setUpdateTime(null)));
       // 测试 parentId 不匹配
       columnSetupMapper.insert(cloneIgnoreId(dbColumnSetup, o -> o.setParentId(null)));
       // 测试 parentList 不匹配
       columnSetupMapper.insert(cloneIgnoreId(dbColumnSetup, o -> o.setParentList(null)));
       // 测试 sonList 不匹配
       columnSetupMapper.insert(cloneIgnoreId(dbColumnSetup, o -> o.setSonList(null)));
       // 测试 isChecked 不匹配
       columnSetupMapper.insert(cloneIgnoreId(dbColumnSetup, o -> o.setIsChecked(null)));
       // 测试 classAliasName 不匹配
       columnSetupMapper.insert(cloneIgnoreId(dbColumnSetup, o -> o.setClassAliasName(null)));
       // 准备参数
       ColumnSetupPageReqVO reqVO = new ColumnSetupPageReqVO();
       reqVO.setClassName(null);
       reqVO.setClassImage(null);
       reqVO.setIntroduction(null);
       reqVO.setClassPageKey(null);
       reqVO.setModelId(null);
       reqVO.setListTempId(null);
       reqVO.setContentTempId(null);
       reqVO.setOnclick(null);
       reqVO.setClassUrl(null);
       reqVO.setMaxNum(null);
       reqVO.setMyOrder(null);
       reqVO.setIsOpenComment(null);
       reqVO.setIsOpenContribute(null);
       reqVO.setStatus(null);
       reqVO.setCreator(null);
       reqVO.setCreateTime(buildBetweenTime(2023, 2, 1, 2023, 2, 28));
       reqVO.setUpdater(null);
       reqVO.setUpdateTime(buildBetweenTime(2023, 2, 1, 2023, 2, 28));
       reqVO.setParentId(null);
       reqVO.setParentList(null);
       reqVO.setSonList(null);
       reqVO.setIsChecked(null);
       reqVO.setClassAliasName(null);

       // 调用
       PageResult<ColumnSetupDO> pageResult = columnSetupService.getColumnSetupPage(reqVO);
       // 断言
       assertEquals(1, pageResult.getTotal());
       assertEquals(1, pageResult.getList().size());
       assertPojoEquals(dbColumnSetup, pageResult.getList().get(0));
    }

}