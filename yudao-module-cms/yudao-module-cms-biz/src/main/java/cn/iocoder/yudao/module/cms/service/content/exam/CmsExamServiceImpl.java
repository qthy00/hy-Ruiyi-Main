package cn.iocoder.yudao.module.cms.service.content.exam;

import cn.iocoder.yudao.framework.common.util.date.LocalDateTimeUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsExamDeleteReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.CmsSubjectTreeVO;
import cn.iocoder.yudao.module.cms.controller.app.exam.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsExamDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.paper.CmsExamPaperDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.paper.CmsExamPaperQuestionDO;
import cn.iocoder.yudao.module.cms.dal.dto.PaperTypeDistributionDTO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsExamMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.paper.CmsExamPaperMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.paper.CmsExamPaperQuestionMapper;
import cn.iocoder.yudao.module.cms.enums.CmsExamPaperStatusEnum;
import cn.iocoder.yudao.module.cms.enums.CmsExamPaperTypeEnum;
import cn.iocoder.yudao.module.cms.service.content.question.CmsQuestionService;
import cn.iocoder.yudao.module.cms.service.subject.CmsSubjectService;
import cn.iocoder.yudao.module.member.dal.dataobject.paper.MemberPaperAnswerDO;
import cn.iocoder.yudao.module.member.dal.dataobject.paper.MemberPaperDO;
import cn.iocoder.yudao.module.member.dal.mysql.paper.MemberPaperAnswerMapper;
import cn.iocoder.yudao.module.member.dal.mysql.paper.MemberPaperMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.PAPER_NOT_EXISTS;

/**
 * 软件类资讯表 - 正常信息 Service 实现类
 *
 * @author 叶福东
 */
@Slf4j
@Service
@Validated
@RequiredArgsConstructor
public class CmsExamServiceImpl implements CmsExamService {

    private final CmsQuestionService questionService;

    private final CmsExamMapper cmsExamMapper;

    private final CmsSubjectService cmsSubjectService;

    private final CmsExamPaperMapper examPaperMapper;

    private final CmsExamPaperQuestionMapper examPaperQuestionMapper;

    private final MemberPaperMapper memberPaperMapper;

    private final MemberPaperAnswerMapper memberPaperAnswerMapper;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppExamPaperRespVO generateExamPaper(AppGenerateExamReqVO reqVO) {
        if (IdUtils.validate(reqVO.getPaperId())) {
            return getPaperById(reqVO.getPaperId());
        }

        // 1. 随机抽题
        List<AppExamPaperRespVO.QuestionDTO> selectedQuestions = new ArrayList<>();
        AppCmsQuestionReqVO req = new AppCmsQuestionReqVO()
                .setSubjectId(reqVO.getSubjectId());

        // 1.5 遍历题型分布
        int order = 1;
        for (PaperTypeDistributionDTO property : reqVO.getQuestionInfo()) {
            Integer type = property.getType();
            Integer count = property.getCount();
            req.setType(type).setAmount(count).setRandom(true);
            Map<Long, List<CmsQuestionDO>> questionsMap = questionService.selectQuestions(req);
            if (questionsMap.isEmpty()) {
                continue;
            }
            for (Map.Entry<Long, List<CmsQuestionDO>> entry1 : questionsMap.entrySet()) {
                List<CmsQuestionDO> questions = entry1.getValue();
                if (questions.isEmpty()) {
                    continue;
                }

                AppExamPaperRespVO.QuestionDTO questionDTO = BeanUtils.toBean(questions.get(0), AppExamPaperRespVO.QuestionDTO.class);
                questionDTO.setQuestionList(BeanUtils.toBean(questions, AppQuestionVO.class));
                questionDTO.setScore(property.getScore());
                questionDTO.setSort(order++);
                selectedQuestions.add(questionDTO);
            }
        }

        // 2. 保存试卷
        CmsExamPaperDO paper = new CmsExamPaperDO();
        paper.setTitle(reqVO.getTitle());
        paper.setDurationMinutes(reqVO.getDurationMinutes());
        paper.setTotalScore(reqVO.getTotalScore());
        paper.setPassScore(reqVO.getPassScore());
        paper.setTotalQuestions(selectedQuestions.size());
        paper.setTypeDistribution(reqVO.getQuestionInfo());
        paper.setUserId(reqVO.getUserId());
        paper.setType(CmsExamPaperTypeEnum.PRACTICE.getCode());
        examPaperMapper.insert(paper);

        // 3. 保存试卷题目
        List<CmsExamPaperQuestionDO> paperQuestions = new ArrayList<>();
        for (AppExamPaperRespVO.QuestionDTO q : selectedQuestions) {
            CmsExamPaperQuestionDO pq = new CmsExamPaperQuestionDO();
            pq.setPaperId(paper.getId());
            pq.setQuestionId(q.getContentId());
            pq.setQuestionType(q.getType());
            pq.setScore(q.getScore());
            pq.setSort(q.getSort());
            paperQuestions.add(pq);
        }
        examPaperQuestionMapper.insertBatch(paperQuestions);

        // 4. 返回
        AppExamPaperRespVO respVO = new AppExamPaperRespVO();
        respVO.setPaperId(paper.getId());
        respVO.setTitle(paper.getTitle());
        respVO.setTotalScore(paper.getTotalScore());
        respVO.setDurationMinutes(paper.getDurationMinutes());
        respVO.setQuestions(selectedQuestions);
        return respVO;
    }

    private AppExamPaperRespVO getPaperById(Long paperId) {
        CmsExamPaperDO paper = examPaperMapper.selectById(paperId);
        if (paper == null) {
            throw exception(EXAM_PAPER_NOT_EXISTS);
        }
        List<AppQuestionVO> flatList = examPaperQuestionMapper.selectQuestionsByPaperId(paperId);

        Map<Long, List<AppQuestionVO>> questionMap = flatList.stream()
                .collect(Collectors.groupingBy(
                        AppQuestionVO::getContentId,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));
        List<AppExamPaperRespVO.QuestionDTO> questions = questionMap.values().stream()
                .map(list -> {
                    // list 里第一个是父题
                    AppExamPaperRespVO.QuestionDTO parent = BeanUtils.toBean(list.get(0), AppExamPaperRespVO.QuestionDTO.class);
                    parent.setQuestionList(list);
                    return parent;
                })
                .toList();

        // 4. 返回
        AppExamPaperRespVO respVO = new AppExamPaperRespVO();
        respVO.setPaperId(paper.getId());
        respVO.setTitle(paper.getTitle());
        respVO.setTotalScore(paper.getTotalScore());
        respVO.setDurationMinutes(paper.getDurationMinutes());
        respVO.setQuestions(questions);
        return respVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppPaperSubmitRespVO submitExamPaper(AppSubmitPaperReqVO reqVO) {
        // 0. 基础校验
        if (reqVO.getAnswers() == null || reqVO.getAnswers().isEmpty()) {
            return new AppPaperSubmitRespVO().setStatus("FAILED");
        }
        CmsExamPaperDO paper = examPaperMapper.selectById(reqVO.getPaperId());
        if (paper == null) {
            throw exception(EXAM_PAPER_NOT_EXISTS);
        }

        // 查询题目，构建 Map 提升判题效率
        Set<Long> questionIds = reqVO.getAnswers().stream()
                .map(AppSubmitPaperReqVO.AnswerDTO::getQuestionId)
                .collect(Collectors.toSet());

        List<CmsQuestionDO> questions = questionService.getQuestionListByQuery(
                new LambdaQueryWrapperX<CmsQuestionDO>().in(CmsQuestionDO::getId, questionIds)
        );

        Map<Long, CmsQuestionDO> questionMap = questions.stream()
                .collect(Collectors.toMap(CmsQuestionDO::getId, q -> q));

        Map<Long, List<CmsQuestionDO>> contentMap = questions.stream()
                .collect(Collectors.groupingBy(CmsQuestionDO::getContentId));

        // 2. 构建用户答案 + 判分
        List<MemberPaperAnswerDO> answers = reqVO.getAnswers().stream()
                .map(answer -> {
                    CmsQuestionDO q = questionMap.get(answer.getQuestionId());
                    if (q == null) {
                        throw exception(EXAM_QUESTION_NOT_EXISTS);
                    }
                    boolean isCorrect = false;
                    BigDecimal score = BigDecimal.ZERO;
                    if (Arrays.asList(0, 1, 2, 3, 4).contains(q.getType())) {
                        isCorrect = q.getAnswer().equals(answer.getAnswer());
                        score = isCorrect ? answer.getScore() : BigDecimal.ZERO;
                    } else if (q.getType() == 8 && Arrays.asList(0, 1, 2, 3, 4).contains(q.getParentSonType())) {
                        List<CmsQuestionDO> childQuestions = contentMap.getOrDefault(q.getContentId(), List.of());
                        isCorrect = q.getAnswer().equals(answer.getAnswer());
                        score = isCorrect
                                ? answer.getScore().divide(BigDecimal.valueOf(childQuestions.size()), 2, RoundingMode.HALF_UP)
                                : BigDecimal.ZERO;
                    }


                    return new MemberPaperAnswerDO()
                            .setUserId(reqVO.getUserId())
                            .setPaperId(reqVO.getPaperId())
                            .setQuestionId(answer.getQuestionId())
                            .setQuestionType(q.getType())
                            .setUserAnswer(answer.getAnswer())
                            .setIsCorrect(isCorrect ? 1 : 0)
                            .setScore(score)
                            .setSpendTime(answer.getSpendTime());

                }).toList();

        // 3. 批量写入答案
        memberPaperAnswerMapper.insertBatch(answers);

        // 4. 计算总分 & 正确率等
        BigDecimal totalScore = answers.stream()
                .map(MemberPaperAnswerDO::getScore)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 创建用户答卷记录
        MemberPaperDO userExam = new MemberPaperDO();
        userExam.setUserId(reqVO.getUserId());
        userExam.setPaperId(reqVO.getPaperId());
        userExam.setStartTime(reqVO.getStartTime());
        userExam.setSubmitTime(reqVO.getSubmitTime());
        userExam.setStatus(CmsExamPaperStatusEnum.SUBMITTED.getStatus());
        userExam.setScore(totalScore);
        memberPaperMapper.insert(userExam);

        return new AppPaperSubmitRespVO()
                .setPaperId(paper.getId())
                .setUserPaperId(userExam.getId())
                .setStatus("SUCCESS");

    }

    @Override
    public AppPaperReportRespVO generatePaperReport(AppGenerateReportReqVO reqVO) {
        CmsExamPaperDO paper = examPaperMapper.selectById(reqVO.getPaperId());
        if (paper == null) {
            throw exception(EXAM_PAPER_NOT_EXISTS);
        }
        MemberPaperDO userExam = memberPaperMapper.selectById(reqVO.getMemberPaperId());
        if (userExam == null) {
            throw exception(PAPER_NOT_EXISTS);
        }
        List<MemberPaperAnswerDO> answers = memberPaperAnswerMapper.selectList(
                new LambdaQueryWrapperX<MemberPaperAnswerDO>()
                        .eq(MemberPaperAnswerDO::getPaperId, reqVO.getPaperId())
                        .eq(MemberPaperAnswerDO::getUserId, reqVO.getUserId()));

        long answerCount = answers.size();
        long incorrectAmount = answers.stream().filter(a -> a.getIsCorrect() == 0).count();
        BigDecimal accuracy = answerCount > 0
                ? BigDecimal.valueOf(answerCount - incorrectAmount).divide(BigDecimal.valueOf(answerCount), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        // 5. 构建题型分布
        Map<Integer, List<MemberPaperAnswerDO>> typeGroup = answers.stream()
                .collect(Collectors.groupingBy(MemberPaperAnswerDO::getQuestionType));

        List<AppPaperReportRespVO.Distribution> distributions = new ArrayList<>();
        for (PaperTypeDistributionDTO distribution : paper.getTypeDistribution()) {
            Integer type = distribution.getType();
            AppPaperReportRespVO.Distribution vo = BeanUtils.toBean(distribution, AppPaperReportRespVO.Distribution.class);

            List<MemberPaperAnswerDO> list = typeGroup.get(type);

            if(list == null){
                vo.setAccuracy(BigDecimal.ZERO)
                        .setTime(0)
                        .setObtainScore(BigDecimal.ZERO);
            }else{
                BigDecimal scoreSum = list.stream().map(MemberPaperAnswerDO::getScore).reduce(BigDecimal.ZERO, BigDecimal::add);
                long correctCount = list.stream().filter(a -> a.getIsCorrect() == 1).count();
                BigDecimal typeAccuracy = BigDecimal.valueOf(correctCount).divide(BigDecimal.valueOf(list.size()), 2, RoundingMode.HALF_UP);
                int spendTime = list.stream().mapToInt(a -> Optional.ofNullable(a.getSpendTime()).orElse(0)).sum();

                vo.setAccuracy(typeAccuracy)
                        .setTime(spendTime)
                        .setObtainScore(scoreSum);
            }
            distributions.add(vo);
        }

        // TODO: 平均分、相较分、排名需要结合全量统计数据


        // 3. 返回 respVO
        return new AppPaperReportRespVO()
                .setUserPaperId(userExam.getId())
                .setPaperId(userExam.getPaperId())
                .setPaperTitle(paper.getTitle())
                .setScore(userExam.getScore())
                .setStartTime(userExam.getStartTime())
                .setTotalScore(paper.getTotalScore())
                .setSpendTime(LocalDateTimeUtils.getDurationInMilliseconds(userExam.getStartTime(), userExam.getSubmitTime()))
                .setCompletionRate(BigDecimal.valueOf(answerCount).divide(BigDecimal.valueOf(paper.getTotalQuestions()), 2, RoundingMode.HALF_UP))
                .setDistribution(distributions)
                .setAccuracy(accuracy)
                .setTotalAmount(paper.getTotalQuestions())
                .setIncorrectAmount((int) incorrectAmount)
                .setStatus("SUCCESS");
    }


// ===================================================================================================


    @Override
    public void deleteContent(CmsExamDeleteReqVO deleteReqVO) {
        for (Long id : deleteReqVO.getIds()) {
            // 校验存在
            validateInfoNewsSoftPublishExists(id, "exam");
            // 删除
            Long userId = WebFrameworkUtils.getLoginUserId();
            cmsExamMapper.deleteContent(id, "exam", userId);
        }
    }

    private void validateInfoNewsSoftPublishExists(Long id, String tableName) {
        if (cmsExamMapper.getContentDetail(id, tableName) == null) {
            throw exception(CONTENT_NOT_EXISTS);
        }
    }

    @Override
    public List<CmsClassificationsRespVO> getClassifications(Long id, String tName, Long siteId) {
        String tableName = "cms_info_" + tName;
        List<CmsClassificationsReqVO> classificationsVO = cmsExamMapper.getClassifications(id, tableName);

        return classificationsVO.stream().map(c -> {
            List<String> value = new ArrayList<>();

            addValueIfPositive(c.getSubjectId(), "subject", c.getSubjectName(), value);
            addValueIfPositive(c.getChapterId(), "chapter", c.getChapterName(), value);
            addValueIfPositive(c.getSectionId(), "section", c.getSectionName(), value);

            List<CmsSubjectTreeVO> tree = cmsSubjectService.getSubjectTree(c.getCategoryId());

            return new CmsClassificationsRespVO()
                    .setValue(value)
                    .setCategoryId(c.getCategoryId())
                    .setCategoryName(c.getCategoryName())
                    .setSubjectTree(tree);
        }).collect(Collectors.toList());
    }


    private void addValueIfPositive(Long id, String prefix, String name, List<String> value) {
        if (id > 0) {
            value.add(prefix + ":" + id + ":" + name);
        }
    }

    @Override
    public List<CmsExamDO> selectQuestionsByPage(int offset, int pageSize) {
        return cmsExamMapper.selectQuestionsByPage(offset, pageSize);
    }

    @Override
    public void updateFingerprints(List<CmsExamDO> documents) {
        cmsExamMapper.updateFingerprints(documents);
    }

    @Override
    public void updateFingerprint(Long id, Long fingerprint) {
        cmsExamMapper.updateFingerprint(id, fingerprint);
    }


}