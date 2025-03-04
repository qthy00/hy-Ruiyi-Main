package cn.iocoder.yudao.module.cms.service.column;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import jakarta.annotation.Resource;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;

import cn.iocoder.yudao.module.cms.controller.admin.column.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.mysql.column.CmsColumnMapper;

import org.springframework.context.annotation.Import;
import java.util.*;

import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;
import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.*;
import static cn.iocoder.yudao.framework.test.core.util.RandomUtils.*;
import static cn.iocoder.yudao.framework.common.util.date.LocalDateTimeUtils.*;
import static cn.iocoder.yudao.framework.common.util.object.ObjectUtils.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link CmsColumnServiceImpl} 的单元测试类
 *
 * @author Lilia
 */
@Import(CmsColumnServiceImpl.class)
public class ColumnManagerServiceImplTest extends BaseDbUnitTest {

    @Resource
    private CmsColumnServiceImpl columnManagerService;

    @Resource
    private CmsColumnMapper cmsColumnMapper;

    @Test
    public void testCreateColumnManager_success() {
        // 准备参数
        CmsColumnSaveReqVO createReqVO = randomPojo(CmsColumnSaveReqVO.class, o->{
            o.setId(null); // 防止 id 被设置
            o.setParentId(CmsColumnDO.PARENT_ID_ROOT);
            o.setStatus(randomCommonStatus());
        });

        // 调用
        Long columnManagerId = columnManagerService.createColumnManager(createReqVO);
        // 断言
        assertNotNull(columnManagerId);
        // 校验记录的属性是否正确
        CmsColumnDO columnManager = cmsColumnMapper.selectById(columnManagerId);
        assertPojoEquals(createReqVO, columnManager, "id");
    }

    //@Test
    //public void testUpdateColumnManager_success() {
    //    // mock 数据
    //    CmsColumnDO dbColumnManager = randomPojo(CmsColumnDO.class, o -> o.setStatus(randomCommonStatus()));
    //    cmsColumnMapper.insert(dbColumnManager);// @Sql: 先插入出一条存在的数据
    //    // 准备参数
    //    CmsColumnSaveReqVO updateReqVO = randomPojo(CmsColumnSaveReqVO.class, o -> {
    //        o.setParentId(CmsColumnDO.PARENT_ID_ROOT);
    //        o.setId(dbColumnManager.getId()); // 设置更新的 ID
    //        o.setStatus(randomCommonStatus());
    //    });
    //
    //    // 调用
    //    columnManagerService.updateColumnManager(updateReqVO);
    //    // 校验是否更新正确
    //    CmsColumnDO columnManager = cmsColumnMapper.selectById(updateReqVO.getId()); // 获取最新的
    //    assertPojoEquals(updateReqVO, columnManager);
    //}

    //@Test
    //public void testUpdateColumnManager_notExists() {
    //    // 准备参数
    //    CmsColumnSaveReqVO updateReqVO = randomPojo(CmsColumnSaveReqVO.class);
    //
    //    // 调用, 并断言异常
    //    assertServiceException(() -> columnManagerService.updateColumnManager(updateReqVO), COLUMN_MANAGER_NOT_EXISTS);
    //}

    @Test
    public void testDeleteColumnManager_success() {
        // mock 数据
        CmsColumnDO dbColumnManager = randomPojo(CmsColumnDO.class);
        cmsColumnMapper.insert(dbColumnManager);// @Sql: 先插入出一条存在的数据
        // 准备参数
        Long id = dbColumnManager.getId();

        // 调用
        columnManagerService.deleteColumnManager(id);
       // 校验数据不存在了
       assertNull(cmsColumnMapper.selectById(id));
    }

    @Test
    public void testDeleteColumnManager_notExists() {
        // 准备参数
        Long id = randomLongId();

        // 调用, 并断言异常
        assertServiceException(() -> columnManagerService.deleteColumnManager(id), COLUMN_MANAGER_NOT_EXISTS);
    }

    @Test
    @Disabled  // TODO 请修改 null 为需要的值，然后删除 @Disabled 注解
    public void testGetColumnManagerList() {
       // mock 数据
       CmsColumnDO dbColumnManager = randomPojo(CmsColumnDO.class, o -> { // 等会查询到
           o.setName(null);
           o.setIsChecked(null);
           o.setIsOpenComment(null);
           o.setIsOpenContribute(null);
           o.setStatus(null);
           o.setCreateTime(null);
       });
       cmsColumnMapper.insert(dbColumnManager);
       // 测试 className 不匹配
       cmsColumnMapper.insert(cloneIgnoreId(dbColumnManager, o -> o.setName(null)));
       // 测试 isChecked 不匹配
       cmsColumnMapper.insert(cloneIgnoreId(dbColumnManager, o -> o.setIsChecked(null)));
       // 测试 isOpenComment 不匹配
       cmsColumnMapper.insert(cloneIgnoreId(dbColumnManager, o -> o.setIsOpenComment(null)));
       // 测试 isOpenContribute 不匹配
       cmsColumnMapper.insert(cloneIgnoreId(dbColumnManager, o -> o.setIsOpenContribute(null)));
       // 测试 status 不匹配
       cmsColumnMapper.insert(cloneIgnoreId(dbColumnManager, o -> o.setStatus(null)));
       // 测试 createTime 不匹配
       cmsColumnMapper.insert(cloneIgnoreId(dbColumnManager, o -> o.setCreateTime(null)));
       // 准备参数
       CmsColumnListReqVO reqVO = new CmsColumnListReqVO();
       reqVO.setName(null);
       reqVO.setIsChecked(null);
       reqVO.setIsOpenComment(null);
       reqVO.setIsOpenContribute(null);
       reqVO.setStatus(null);
       reqVO.setCreateTime(buildBetweenTime(2023, 2, 1, 2023, 2, 28));

       // 调用
       List<CmsColumnDO> list = columnManagerService.getColumnManagerList(reqVO);
       // 断言
       assertEquals(1, list.size());
       assertPojoEquals(dbColumnManager, list.get(0));
    }

}