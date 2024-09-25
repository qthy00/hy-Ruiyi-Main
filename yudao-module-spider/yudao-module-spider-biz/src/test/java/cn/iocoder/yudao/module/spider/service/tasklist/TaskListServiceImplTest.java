package cn.iocoder.yudao.module.spider.service.tasklist;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;

import jakarta.annotation.Resource;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;

import cn.iocoder.yudao.module.spider.controller.admin.tasklist.vo.*;
import cn.iocoder.yudao.module.spider.dal.dataobject.tasklist.TaskListDO;
import cn.iocoder.yudao.module.spider.dal.mysql.tasklist.TaskListMapper;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

import jakarta.annotation.Resource;
import org.springframework.context.annotation.Import;
import java.util.*;
import java.time.LocalDateTime;

import static cn.hutool.core.util.RandomUtil.*;
import static cn.iocoder.yudao.module.spider.enums.ErrorCodeConstants.*;
import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.*;
import static cn.iocoder.yudao.framework.test.core.util.RandomUtils.*;
import static cn.iocoder.yudao.framework.common.util.date.LocalDateTimeUtils.*;
import static cn.iocoder.yudao.framework.common.util.object.ObjectUtils.*;
import static cn.iocoder.yudao.framework.common.util.date.DateUtils.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * {@link TaskListServiceImpl} 的单元测试类
 *
 * @author 叶福东
 */
@Import(TaskListServiceImpl.class)
public class TaskListServiceImplTest extends BaseDbUnitTest {

    @Resource
    private TaskListServiceImpl taskListService;

    @Resource
    private TaskListMapper taskListMapper;

    @Test
    public void testCreateTaskList_success() {
        // 准备参数
        TaskListSaveReqVO createReqVO = randomPojo(TaskListSaveReqVO.class).setId(null);

        // 调用
        Integer taskListId = taskListService.createTaskList(createReqVO);
        // 断言
        assertNotNull(taskListId);
        // 校验记录的属性是否正确
        TaskListDO taskList = taskListMapper.selectById(taskListId);
        assertPojoEquals(createReqVO, taskList, "id");
    }

    @Test
    public void testUpdateTaskList_success() {
        // mock 数据
        TaskListDO dbTaskList = randomPojo(TaskListDO.class);
        taskListMapper.insert(dbTaskList);// @Sql: 先插入出一条存在的数据
        // 准备参数
        TaskListSaveReqVO updateReqVO = randomPojo(TaskListSaveReqVO.class, o -> {
            o.setId(dbTaskList.getId()); // 设置更新的 ID
        });

        // 调用
        taskListService.updateTaskList(updateReqVO);
        // 校验是否更新正确
        TaskListDO taskList = taskListMapper.selectById(updateReqVO.getId()); // 获取最新的
        assertPojoEquals(updateReqVO, taskList);
    }

    @Test
    public void testUpdateTaskList_notExists() {
        // 准备参数
        TaskListSaveReqVO updateReqVO = randomPojo(TaskListSaveReqVO.class);

        // 调用, 并断言异常
        assertServiceException(() -> taskListService.updateTaskList(updateReqVO), TASK_LIST_NOT_EXISTS);
    }

    @Test
    public void testDeleteTaskList_success() {
        // mock 数据
        TaskListDO dbTaskList = randomPojo(TaskListDO.class);
        taskListMapper.insert(dbTaskList);// @Sql: 先插入出一条存在的数据
        // 准备参数
        Integer id = dbTaskList.getId();

        // 调用
        taskListService.deleteTaskList(id);
       // 校验数据不存在了
       assertNull(taskListMapper.selectById(id));
    }

    @Test
    public void testDeleteTaskList_notExists() {
        // 准备参数
        Integer id = randomIntegerId();

        // 调用, 并断言异常
        assertServiceException(() -> taskListService.deleteTaskList(id), TASK_LIST_NOT_EXISTS);
    }

    @Test
    @Disabled  // TODO 请修改 null 为需要的值，然后删除 @Disabled 注解
    public void testGetTaskListPage() {
       // mock 数据
       TaskListDO dbTaskList = randomPojo(TaskListDO.class, o -> { // 等会查询到
           o.setCreateTime(null);
           o.setStatus(null);
           o.setTaskName(null);
           o.setDataVolume(null);
           o.setTaskUrl(null);
           o.setTaskText(null);
       });
       taskListMapper.insert(dbTaskList);
       // 测试 createTime 不匹配
       taskListMapper.insert(cloneIgnoreId(dbTaskList, o -> o.setCreateTime(null)));
       // 测试 status 不匹配
       taskListMapper.insert(cloneIgnoreId(dbTaskList, o -> o.setStatus(null)));
       // 测试 taskName 不匹配
       taskListMapper.insert(cloneIgnoreId(dbTaskList, o -> o.setTaskName(null)));
       // 测试 dataVolume 不匹配
       taskListMapper.insert(cloneIgnoreId(dbTaskList, o -> o.setDataVolume(null)));
       // 测试 taskUrl 不匹配
       taskListMapper.insert(cloneIgnoreId(dbTaskList, o -> o.setTaskUrl(null)));
       // 测试 taskText 不匹配
       taskListMapper.insert(cloneIgnoreId(dbTaskList, o -> o.setTaskText(null)));
       // 准备参数
       TaskListPageReqVO reqVO = new TaskListPageReqVO();
       reqVO.setCreateTime(buildBetweenTime(2023, 2, 1, 2023, 2, 28));
       reqVO.setStatus(null);
       reqVO.setTaskName(null);
       reqVO.setDataVolume(buildBetweenTime(2023, 2, 1, 2023, 2, 28));
       reqVO.setTaskUrl(null);
       reqVO.setTaskText(null);

       // 调用
       PageResult<TaskListDO> pageResult = taskListService.getTaskListPage(reqVO);
       // 断言
       assertEquals(1, pageResult.getTotal());
       assertEquals(1, pageResult.getList().size());
       assertPojoEquals(dbTaskList, pageResult.getList().get(0));
    }

}