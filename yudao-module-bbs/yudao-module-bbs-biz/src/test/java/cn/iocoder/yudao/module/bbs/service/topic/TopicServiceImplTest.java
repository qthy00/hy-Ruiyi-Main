package cn.iocoder.yudao.module.bbs.service.topic;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;

import jakarta.annotation.Resource;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;

import cn.iocoder.yudao.module.bbs.controller.admin.topic.vo.*;
import cn.iocoder.yudao.module.bbs.dal.dataobject.topic.TopicDO;
import cn.iocoder.yudao.module.bbs.dal.mysql.topic.TopicMapper;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

import jakarta.annotation.Resource;
import org.springframework.context.annotation.Import;
import java.util.*;
import java.time.LocalDateTime;

import static cn.hutool.core.util.RandomUtil.*;
import static cn.iocoder.yudao.module.bbs.enums.ErrorCodeConstants.*;
import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.*;
import static cn.iocoder.yudao.framework.test.core.util.RandomUtils.*;
import static cn.iocoder.yudao.framework.common.util.date.LocalDateTimeUtils.*;
import static cn.iocoder.yudao.framework.common.util.object.ObjectUtils.*;
import static cn.iocoder.yudao.framework.common.util.date.DateUtils.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * {@link TopicServiceImpl} 的单元测试类
 *
 * @author Lilia
 */
@Import(TopicServiceImpl.class)
public class TopicServiceImplTest extends BaseDbUnitTest {

    @Resource
    private TopicServiceImpl topicService;

    @Resource
    private TopicMapper topicMapper;

    @Test
    public void testCreateTopic_success() {
        // 准备参数
        TopicSaveReqVO createReqVO = randomPojo(TopicSaveReqVO.class).setId(null);

        // 调用
        Long topicId = topicService.createTopic(createReqVO);
        // 断言
        assertNotNull(topicId);
        // 校验记录的属性是否正确
        TopicDO topic = topicMapper.selectById(topicId);
        assertPojoEquals(createReqVO, topic, "id");
    }

    @Test
    public void testUpdateTopic_success() {
        // mock 数据
        TopicDO dbTopic = randomPojo(TopicDO.class);
        topicMapper.insert(dbTopic);// @Sql: 先插入出一条存在的数据
        // 准备参数
        TopicSaveReqVO updateReqVO = randomPojo(TopicSaveReqVO.class, o -> {
            o.setId(dbTopic.getId()); // 设置更新的 ID
        });

        // 调用
        topicService.updateTopic(updateReqVO);
        // 校验是否更新正确
        TopicDO topic = topicMapper.selectById(updateReqVO.getId()); // 获取最新的
        assertPojoEquals(updateReqVO, topic);
    }

    @Test
    public void testUpdateTopic_notExists() {
        // 准备参数
        TopicSaveReqVO updateReqVO = randomPojo(TopicSaveReqVO.class);

        // 调用, 并断言异常
        assertServiceException(() -> topicService.updateTopic(updateReqVO), TOPIC_NOT_EXISTS);
    }

    @Test
    public void testDeleteTopic_success() {
        // mock 数据
        TopicDO dbTopic = randomPojo(TopicDO.class);
        topicMapper.insert(dbTopic);// @Sql: 先插入出一条存在的数据
        // 准备参数
        Long id = dbTopic.getId();

        // 调用
        topicService.deleteTopic(id);
       // 校验数据不存在了
       assertNull(topicMapper.selectById(id));
    }

    @Test
    public void testDeleteTopic_notExists() {
        // 准备参数
        Long id = randomLongId();

        // 调用, 并断言异常
        assertServiceException(() -> topicService.deleteTopic(id), TOPIC_NOT_EXISTS);
    }

    @Test
    @Disabled  // TODO 请修改 null 为需要的值，然后删除 @Disabled 注解
    public void testGetTopicPage() {
       // mock 数据
       TopicDO dbTopic = randomPojo(TopicDO.class, o -> { // 等会查询到
           o.setTopic(null);
           o.setSort(null);
           o.setCreateTime(null);
       });
       topicMapper.insert(dbTopic);
       // 测试 topic 不匹配
       topicMapper.insert(cloneIgnoreId(dbTopic, o -> o.setTopic(null)));
       // 测试 sort 不匹配
       topicMapper.insert(cloneIgnoreId(dbTopic, o -> o.setSort(null)));
       // 测试 createTime 不匹配
       topicMapper.insert(cloneIgnoreId(dbTopic, o -> o.setCreateTime(null)));
       // 准备参数
       TopicPageReqVO reqVO = new TopicPageReqVO();
       reqVO.setTopic(null);
       reqVO.setSort(null);
       reqVO.setCreateTime(buildBetweenTime(2023, 2, 1, 2023, 2, 28));

       // 调用
       PageResult<TopicDO> pageResult = topicService.getTopicPage(reqVO);
       // 断言
       assertEquals(1, pageResult.getTotal());
       assertEquals(1, pageResult.getList().size());
       assertPojoEquals(dbTopic, pageResult.getList().get(0));
    }

}