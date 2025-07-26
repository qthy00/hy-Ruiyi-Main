package cn.iocoder.yudao.module.tools.service.testSession;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.module.tools.controller.app.mentalTest.mbti.vo.MbtiResult;
import cn.iocoder.yudao.module.tools.controller.app.mentalTest.mbti.vo.QuestionnaireRespVO;
import cn.iocoder.yudao.module.tools.controller.app.mentalTest.mbti.vo.SubmitQuestionnaireVO;
import cn.iocoder.yudao.module.tools.enums.questionnaire.QuestionnaireTypeEnum;
import jakarta.validation.*;
import cn.iocoder.yudao.module.tools.controller.admin.testSession.vo.*;
import cn.iocoder.yudao.module.tools.dal.dataobject.testSession.TestSessionDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

import java.io.IOException;
import java.util.Map;

/**
 * 测试记录 Service 接口
 *
 * @author Lilia
 */
public interface TestSessionService {

    /**
     * 创建测试记录
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createTestSession(@Valid TestSessionSaveReqVO createReqVO);
    Long initTestSession(Long userId, Long siteId, Integer testType);
    /**
     * 更新测试记录
     *
     * @param updateReqVO 更新信息
     */
    void updateTestSession(@Valid TestSessionSaveReqVO updateReqVO);

    /**
     * 删除测试记录
     *
     * @param id 编号
     */
    void deleteTestSession(Long id);

    /**
     * 获得测试记录
     *
     * @param id 编号
     * @return 测试记录
     */
    TestSessionDO getTestSession(Long id);

    /**
     * 获得测试记录分页
     *
     * @param pageReqVO 分页查询
     * @return 测试记录分页
     */
    PageResult<TestSessionDO> getTestSessionPage(TestSessionPageReqVO pageReqVO);
    PageResult<TestSessionDO> getTestSessionPageByUserId(Long userId, Long siteId, PageParam pageParam);

    void evaluate(SubmitQuestionnaireVO reqVO, Long userId) throws IOException;


    MbtiResult getSessionResult(Long userId, Long id);


}