package cn.iocoder.yudao.module.cms.service.feedback;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;

import jakarta.annotation.Resource;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;

import cn.iocoder.yudao.module.cms.controller.admin.feedback.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.feedback.CmsFeedbackDO;
import cn.iocoder.yudao.module.cms.dal.mysql.feedback.CmsFeedbackMapper;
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
 * {@link CmsFeedbackServiceImpl} 的单元测试类
 *
 * @author 叶福东
 */
@Import(CmsFeedbackServiceImpl.class)
public class CmsFeedbackServiceImplTest extends BaseDbUnitTest {

    @Resource
    private CmsFeedbackServiceImpl feedbackService;

    @Resource
    private CmsFeedbackMapper feedbackMapper;

    @Test
    public void testCreateFeedback_success() {
        // 准备参数
        CmsFeedbackSaveReqVO createReqVO = randomPojo(CmsFeedbackSaveReqVO.class).setId(null);

        // 调用
        Long feedbackId = feedbackService.createFeedback(createReqVO);
        // 断言
        assertNotNull(feedbackId);
        // 校验记录的属性是否正确
        CmsFeedbackDO feedback = feedbackMapper.selectById(feedbackId);
        assertPojoEquals(createReqVO, feedback, "id");
    }

    @Test
    public void testUpdateFeedback_success() {
        // mock 数据
        CmsFeedbackDO dbFeedback = randomPojo(CmsFeedbackDO.class);
        feedbackMapper.insert(dbFeedback);// @Sql: 先插入出一条存在的数据
        // 准备参数
        CmsFeedbackSaveReqVO updateReqVO = randomPojo(CmsFeedbackSaveReqVO.class, o -> {
            o.setId(dbFeedback.getId()); // 设置更新的 ID
        });

        // 调用
        feedbackService.updateFeedback(updateReqVO);
        // 校验是否更新正确
        CmsFeedbackDO feedback = feedbackMapper.selectById(updateReqVO.getId()); // 获取最新的
        assertPojoEquals(updateReqVO, feedback);
    }

    @Test
    public void testUpdateFeedback_notExists() {
        // 准备参数
        CmsFeedbackSaveReqVO updateReqVO = randomPojo(CmsFeedbackSaveReqVO.class);

        // 调用, 并断言异常
        assertServiceException(() -> feedbackService.updateFeedback(updateReqVO), FEEDBACK_NOT_EXISTS);
    }

    @Test
    public void testDeleteFeedback_success() {
        // mock 数据
        CmsFeedbackDO dbFeedback = randomPojo(CmsFeedbackDO.class);
        feedbackMapper.insert(dbFeedback);// @Sql: 先插入出一条存在的数据
        // 准备参数
        Long id = dbFeedback.getId();

        // 调用
        feedbackService.deleteFeedback(id);
       // 校验数据不存在了
       assertNull(feedbackMapper.selectById(id));
    }

    @Test
    public void testDeleteFeedback_notExists() {
        // 准备参数
        Long id = randomLongId();

        // 调用, 并断言异常
        assertServiceException(() -> feedbackService.deleteFeedback(id), FEEDBACK_NOT_EXISTS);
    }

    @Test
    @Disabled  // TODO 请修改 null 为需要的值，然后删除 @Disabled 注解
    public void testGetFeedbackPage() {
       // mock 数据
       CmsFeedbackDO dbFeedback = randomPojo(CmsFeedbackDO.class, o -> { // 等会查询到
           o.setUserId(null);
           o.setUserNickname(null);
           o.setAnonymous(null);
           o.setType(null);
           o.setDataId(null);
           o.setText(null);
           o.setCreateTime(null);
       });
       feedbackMapper.insert(dbFeedback);
       // 测试 userId 不匹配
       feedbackMapper.insert(cloneIgnoreId(dbFeedback, o -> o.setUserId(null)));
       // 测试 userNickname 不匹配
       feedbackMapper.insert(cloneIgnoreId(dbFeedback, o -> o.setUserNickname(null)));
       // 测试 anonymous 不匹配
       feedbackMapper.insert(cloneIgnoreId(dbFeedback, o -> o.setAnonymous(null)));
       // 测试 type 不匹配
       feedbackMapper.insert(cloneIgnoreId(dbFeedback, o -> o.setType(null)));
       // 测试 dataId 不匹配
       feedbackMapper.insert(cloneIgnoreId(dbFeedback, o -> o.setDataId(null)));
       // 测试 text 不匹配
       feedbackMapper.insert(cloneIgnoreId(dbFeedback, o -> o.setText(null)));
       // 测试 createTime 不匹配
       feedbackMapper.insert(cloneIgnoreId(dbFeedback, o -> o.setCreateTime(null)));
       // 准备参数
       CmsFeedbackPageReqVO reqVO = new CmsFeedbackPageReqVO();
       reqVO.setUserId(null);
       reqVO.setUserNickname(null);
       reqVO.setAnonymous(null);
       reqVO.setType(null);
       reqVO.setDataId(null);
       reqVO.setText(null);
       reqVO.setCreateTime(buildBetweenTime(2023, 2, 1, 2023, 2, 28));

       // 调用
       PageResult<CmsFeedbackDO> pageResult = feedbackService.getFeedbackPage(reqVO);
       // 断言
       assertEquals(1, pageResult.getTotal());
       assertEquals(1, pageResult.getList().size());
       assertPojoEquals(dbFeedback, pageResult.getList().get(0));
    }

}