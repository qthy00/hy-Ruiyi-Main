package cn.iocoder.yudao.module.tools.service.testSession;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.infra.enums.ErrorCodeConstants;
import cn.iocoder.yudao.module.tools.controller.app.mentalTest.mbti.vo.MbtiResult;
import cn.iocoder.yudao.module.tools.controller.app.mentalTest.mbti.vo.SubmitQuestionnaireVO;
import cn.iocoder.yudao.module.tools.dal.dataobject.testSession.Questionnaire;
import cn.iocoder.yudao.module.tools.service.mentalTest.mbti.MbtiDescriptions;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import cn.iocoder.yudao.module.tools.controller.admin.testSession.vo.*;
import cn.iocoder.yudao.module.tools.dal.dataobject.testSession.TestSessionDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.tools.dal.mysql.testSession.TestSessionMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.tools.enums.ErrorCodeConstants.*;

/**
 * 测试记录 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
@RequiredArgsConstructor
public class TestSessionServiceImpl implements TestSessionService {


    private final TestSessionMapper testSessionMapper;


    private final ResourceLoader resourceLoader;

    @Override
    public Long initTestSession(Long userId, Long siteId, Integer testType) {
        // 检查是否已有未提交的测试会话
        TestSessionDO existingSession = validateTestSessionExists(userId, siteId, testType);
        if (existingSession != null) {
            return existingSession.getId();
        }
        // 创建新的测试会话
        TestSessionDO newSession = new TestSessionDO();
        newSession.setId(IdUtils.getSnowflakeId());
        newSession.setUserId(userId);
        newSession.setSiteId(siteId);
        newSession.setTestType(testType);
        newSession.setTestTime(LocalDateTime.now());

        testSessionMapper.insert(newSession);
        return newSession.getId();
    }

    @Override
    public Long createTestSession(TestSessionSaveReqVO createReqVO) {
        // 插入
        TestSessionDO testSession = BeanUtils.toBean(createReqVO, TestSessionDO.class);
        testSessionMapper.insert(testSession);
        // 返回
        return testSession.getId();
    }


    @Override
    public void updateTestSession(TestSessionSaveReqVO updateReqVO) {
        // 校验存在
        validateTestSessionExists(updateReqVO.getId());
        // 更新
        TestSessionDO updateObj = BeanUtils.toBean(updateReqVO, TestSessionDO.class);
        testSessionMapper.updateById(updateObj);
    }

    @Override
    public void deleteTestSession(Long id) {
        // 校验存在
        validateTestSessionExists(id);
        // 删除
        testSessionMapper.deleteById(id);
    }

    private void validateTestSessionExists(Long id) {
        if (testSessionMapper.selectById(id) == null) {
            throw exception(TEST_SESSION_NOT_EXISTS);
        }
    }

    private TestSessionDO validateTestSessionExists(Long userId, Long siteId, Integer testType) {
        return testSessionMapper.selectList(new LambdaQueryWrapperX<TestSessionDO>()
                .eq(TestSessionDO::getUserId, userId)
                .eq(TestSessionDO::getSiteId, siteId)
                .eq(TestSessionDO::getTestType, testType)
                .isNull(TestSessionDO::getSubmittedTime) // 只查未提交的
                .orderByDesc(TestSessionDO::getUpdateTime)
                .last("LIMIT 1") // 只取最新的一条
        ).stream().findFirst().orElse(null);
    }

    @Override
    public TestSessionDO getTestSession(Long id) {
        return testSessionMapper.selectById(id);
    }

    @Override
    public PageResult<TestSessionDO> getTestSessionPage(TestSessionPageReqVO pageReqVO) {
        return testSessionMapper.selectPage(pageReqVO);
    }


    @Override
    public MbtiResult evaluate(SubmitQuestionnaireVO reqVO, Long userId) throws IOException {

        LocalDateTime now = LocalDateTimeUtil.now();

        Map<String, Integer> scoreMap = new HashMap<>(Map.of(
                "E", 0,
                "I", 0,
                "S", 0,
                "N", 0,
                "T", 0,
                "F", 0,
                "J", 0,
                "P", 0
        ));

        Resource resource = resourceLoader.getResource("classpath:questionnaire/mbti_200.json");
        if (!resource.exists()) {
            throw exception(ErrorCodeConstants.FILE_NOT_EXISTS);
        }

        File file = resource.getFile();
        List<Questionnaire> questions = JsonUtils.parseArray(file, Questionnaire.class);

        Map<Integer, Questionnaire> questionMap = questions.stream()
                .collect(Collectors.toMap(Questionnaire::getId, q -> q));

        for (Map.Entry<Integer, String> entry : reqVO.getAnswers().entrySet()) {
            Questionnaire q = questionMap.get(entry.getKey());
            if (q == null) continue;

            String selected = entry.getValue();
            String value = "A".equalsIgnoreCase(selected) ? q.getOptionAValue() : q.getOptionBValue();

            if (value != null) {
                scoreMap.put(value, scoreMap.getOrDefault(value, 0) + 1);
            }

        }
        String type = getType(scoreMap);
        String description = MbtiDescriptions.getDescription(type);

        TestSessionDO testSession = testSessionMapper.selectById(reqVO.getSessionId());

        testSession.setDimensionScores(scoreMap)
                .setResultType(type)
                .setAnswers(reqVO.getAnswers())
                .setResultSummary(description)
                .setSubmittedTime(now);

        testSessionMapper.updateById(testSession);

        return new MbtiResult(type, scoreMap, description);
    }


    private String getType(Map<String, Integer> scores) {
        return (scores.get("E") >= scores.get("I") ? "E" : "I") +
                (scores.get("S") >= scores.get("N") ? "S" : "N") +
                (scores.get("T") >= scores.get("F") ? "T" : "F") +
                (scores.get("J") >= scores.get("P") ? "J" : "P");
    }


}