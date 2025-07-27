package cn.iocoder.yudao.module.tools.service.testSession;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.infra.enums.ErrorCodeConstants;
import cn.iocoder.yudao.module.tools.controller.app.mentalTest.mbti.vo.MbtiResult;
import cn.iocoder.yudao.module.tools.controller.app.mentalTest.mbti.vo.SubmitQuestionnaireVO;
import cn.iocoder.yudao.module.tools.dal.dataobject.testSession.Questionnaire;
import cn.iocoder.yudao.module.tools.enums.questionnaire.MbtiTypeEnum;
import cn.iocoder.yudao.module.tools.enums.questionnaire.QuestionnaireTypeEnum;
import cn.iocoder.yudao.module.tools.service.mentalTest.mbti.MbtiDescriptions;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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
@Slf4j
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
    public PageResult<TestSessionDO> getTestSessionPageByUserId(Long userId, Long siteId, PageParam pageParam) {
        TestSessionPageReqVO pageReqVO = new TestSessionPageReqVO().setUserId(userId).setSiteId(siteId);
        pageReqVO.setPageNo(pageParam.getPageNo()).setPageSize(pageParam.getPageSize());
        return testSessionMapper.selectPage(pageParam, new LambdaQueryWrapperX<TestSessionDO>()
                .eq(TestSessionDO::getSiteId, siteId)
                .eq(TestSessionDO::getUserId, userId)
                .isNotNull(TestSessionDO::getSubmittedTime)
                .orderByDesc(TestSessionDO::getId));
    }


    @Override
    public void evaluate(SubmitQuestionnaireVO reqVO, Long userId) throws IOException {
        LocalDateTime now = LocalDateTimeUtil.now();

        QuestionnaireTypeEnum questionnaireType = QuestionnaireTypeEnum.getByName(reqVO.getTestType());
        if (questionnaireType == null) {
            throw exception(TEST_QUESTIONNAIRE_NOT_EXISTS);
        }

        String resourcePath = questionnaireType.getFilePath();
        if(resourcePath == null) {
            throw exception(TEST_QUESTIONNAIRE_NOT_EXISTS);
        }

        Resource resource = resourceLoader.getResource(resourcePath);
        if (!resource.exists()) {
            throw exception(TEST_QUESTIONNAIRE_NOT_EXISTS);
        }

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

        List<Questionnaire> questions;
        try (InputStream inputStream = resource.getInputStream()) {
            questions = JsonUtils.parseArray(inputStream, Questionnaire.class);
        } catch (IOException e) {
            log.error("加载问卷失败", e);
            throw exception(TEST_QUESTIONNAIRE_NOT_EXISTS);
        }

        if (CollUtil.isEmpty(questions)) {
            throw exception(TEST_QUESTIONNAIRE_PASS_FAILED);
        }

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
    }

    @Override
    public MbtiResult getSessionResult(Long userId, Long id) {
        TestSessionDO session = testSessionMapper.selectOne(
                new LambdaQueryWrapperX<TestSessionDO>()
                        .eq(TestSessionDO::getId, id)
                        .eq(TestSessionDO::getUserId, userId)
        );

        if (session == null) {
            throw exception(TEST_SESSION_NOT_EXISTS);
        }
        // 2. 获取 MBTI 字母描述列表
        Map<String, MbtiResult.Letter> letterMap = loadLetterMap();

        // 3. 根据结果类型提取字符列表
        List<MbtiResult.Letter> charList = session.getResultType().toUpperCase().chars()
                .mapToObj(c -> letterMap.getOrDefault(String.valueOf((char) c), null))
                .filter(Objects::nonNull)
                .toList();

        // 4. 加载对应 MBTI 类型的详细结果数据
        MbtiTypeEnum typeEnum = MbtiTypeEnum.getByName(session.getResultType());
        MbtiResult result = loadMbtiResultByType(typeEnum);

        Map<String, Integer> scores = session.getDimensionScores();
        List<MbtiResult.Progress> progresses = convertToProgressData(scores);
        result.setCharList(charList);
        result.setDimensions(progresses);
        return result;
    }


    public List<MbtiResult.Progress> convertToProgressData(Map<String, Integer> scoreMap) {
        List<MbtiResult.Progress> result = new ArrayList<>();

        // 定义每一维度的组合
        List<String[]> dimensions = List.of(
                new String[]{"I", "E", "内向(I)", "外向(E)", "#21395a", "#d85742"},
                new String[]{"N", "S", "直觉(N)", "实感(S)", "#d64c2f", "#0686ad"},
                new String[]{"F", "T", "情感(F)", "思考(T)", "#325b49", "#fb8919"},
                new String[]{"J", "P", "判断(J)", "知觉(P)", "#fc8416", "#3e3a39"}
        );

        for (String[] pair : dimensions) {
            String left = pair[0], right = pair[1];
            String leftLabel = pair[2], rightLabel = pair[3];

            int leftScore = scoreMap.getOrDefault(left, 0);
            int rightScore = scoreMap.getOrDefault(right, 0);
            int total = leftScore + rightScore;

            int leftPercent = total > 0 ? Math.round((leftScore * 100.0f) / total) : 0;
            int rightPercent = 100 - leftPercent;

            MbtiResult.Progress vo = new MbtiResult.Progress();
            vo.setLabel(String.format("%s - %s", leftLabel, rightLabel));
            vo.setPercentage(String.format("%d%% - %d%%", leftPercent, rightPercent));
            vo.setLeftPercent(leftPercent);
            vo.setRightPercent(rightPercent);
            vo.setLeftColor(pair[4]);
            vo.setRightColor(pair[5]);

            result.add(vo);
        }

        return result;
    }

    private MbtiResult loadMbtiResultByType(MbtiTypeEnum typeEnum) {
        if (typeEnum == null) {
            return new MbtiResult();
        }
        MbtiResult mbtiResult = new MbtiResult();

        Resource resource = resourceLoader.getResource(typeEnum.getFilePath());
        //Resource resource = resourceLoader.getResource("classpath:questionnaire/mbti-result/ENTJ.json");

        try (InputStream inputStream = resource.getInputStream()) {
            mbtiResult = JsonUtils.parseObject(inputStream, MbtiResult.class);
        } catch (IOException e) {
            log.error("加载 MBTI 类型描述失败, type = {}", typeEnum.name(), e);
            throw exception(TEST_QUESTIONNAIRE_RESULT_NOT_EXISTS);
        }

        if (mbtiResult == null) {
            mbtiResult = new MbtiResult();
        }
        MbtiResult.Proportion proportion = new MbtiResult.Proportion();
        proportion.setGlobal(typeEnum.getGlobalPer());
        proportion.setMale(typeEnum.getMalePer());
        proportion.setFemale(typeEnum.getFemalePer());
        mbtiResult.setProportion(proportion);
        return mbtiResult;
    }

    private Map<String, MbtiResult.Letter> loadLetterMap() {
        //try {
        //    Resource resource = resourceLoader.getResource("classpath:questionnaire/mbti-result/trait.json");
        //    File file = resource.getFile();
        //
        //    List<MbtiResult.Letter> letters = JsonUtils.parseArray(file, MbtiResult.Letter.class);
        //    return letters.stream().collect(Collectors.toMap(MbtiResult.Letter::getLetter, l -> l));
        //} catch (Exception e) {
        //    log.error("加载 MBTI 字母描述失败", e);
        //    return Collections.emptyMap();
        //}

        Resource resource = resourceLoader.getResource("classpath:questionnaire/mbti-result/trait.json");
        try (InputStream inputStream = resource.getInputStream()) {
            List<MbtiResult.Letter> letters = JsonUtils.parseArray(inputStream, MbtiResult.Letter.class);
            return letters.stream().collect(Collectors.toMap(MbtiResult.Letter::getLetter, l -> l));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private String getType(Map<String, Integer> scores) {
        return (scores.get("E") >= scores.get("I") ? "E" : "I") +
                (scores.get("S") >= scores.get("N") ? "S" : "N") +
                (scores.get("T") >= scores.get("F") ? "T" : "F") +
                (scores.get("J") >= scores.get("P") ? "J" : "P");
    }


}