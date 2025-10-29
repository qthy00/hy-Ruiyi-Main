package cn.iocoder.yudao.module.cms.member.service.qBank.paper;

import cn.iocoder.yudao.framework.common.util.date.LocalDateTimeUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.cms.controller.app.content.qBank.vo.QuestionWithAnswerVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.paper.CmsExamPaperDO;
import cn.iocoder.yudao.module.cms.dal.dto.PaperTypeDistributionDTO;
import cn.iocoder.yudao.module.cms.dal.mysql.paper.CmsExamPaperMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.paper.CmsExamPaperQuestionMapper;
import cn.iocoder.yudao.module.cms.enums.CmsExamPaperStatusEnum;
import cn.iocoder.yudao.module.cms.member.controller.app.qBank.paper.vo.*;
import cn.iocoder.yudao.module.cms.member.listener.event.QBankAddMistakeEvent;
import cn.iocoder.yudao.module.cms.service.content.question.CmsQuestionService;
import cn.iocoder.yudao.module.member.dal.dataobject.qBank.paper.MemberPaperAnswerDO;
import cn.iocoder.yudao.module.member.dal.dataobject.qBank.paper.MemberPaperDO;
import cn.iocoder.yudao.module.member.dal.mysql.qBank.paper.MemberPaperAnswerMapper;
import cn.iocoder.yudao.module.member.dal.mysql.qBank.paper.MemberPaperMapper;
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
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.EXAM_PAPER_NOT_EXISTS;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.EXAM_QUESTION_NOT_EXISTS;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.PAPER_NOT_EXISTS;

/**
 * @author Lilia
 * @Description
 * @date 2025/9/17 15:47
 **/
@Slf4j
@Service
@Validated
@RequiredArgsConstructor
public class QBankMemberPaperServiceImpl implements QBankMemberPaperService{


    private final CmsQuestionService questionService;

    private final CmsExamPaperMapper examPaperMapper;

    private final CmsExamPaperQuestionMapper examPaperQuestionMapper;

    private final MemberPaperMapper memberPaperMapper;

    private final MemberPaperAnswerMapper memberPaperAnswerMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppPaperSubmitRespVO submitExamPaper(AppSubmitPaperReqVO reqVO) {
        // 0. 基础校验
        if (reqVO.getAnswers() == null || reqVO.getAnswers().isEmpty()) {
            return new AppPaperSubmitRespVO().setStatus("FAILED");
        }
        CmsExamPaperDO paper = selectPaperById(reqVO.getPaperId());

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
                    int isCorrect = -1;
                    BigDecimal score = BigDecimal.ZERO;
                    if (Arrays.asList(0, 1, 2, 3, 4).contains(q.getType())) {
                        isCorrect = q.getAnswer().equals(answer.getAnswer()) ? 1 : 0;
                        score = isCorrect == 1 ? answer.getScore() : BigDecimal.ZERO;
                    } else if (q.getType() == 8 && Arrays.asList(0, 1, 2, 3, 4).contains(q.getParentSonType())) {
                        List<CmsQuestionDO> childQuestions = contentMap.getOrDefault(q.getContentId(), List.of());
                        isCorrect = q.getAnswer().equals(answer.getAnswer()) ? 1 : 0;
                        score = isCorrect == 1
                                ? answer.getScore().divide(BigDecimal.valueOf(childQuestions.size()), 2, RoundingMode.HALF_UP)
                                : BigDecimal.ZERO;
                    }

                    // 记录错题
                    if(isCorrect == 0) {
                        SpringUtils.publishEvent(new QBankAddMistakeEvent(this, q, reqVO.getUserId(),answer.getTypeName(), TenantContextHolder.getTenantId()));
                    }

                    return new MemberPaperAnswerDO()
                            .setUserId(reqVO.getUserId())
                            .setPaperId(reqVO.getPaperId())
                            .setQuestionId(answer.getQuestionId())
                            .setQuestionType(q.getType())
                            .setUserAnswer(answer.getAnswer())
                            .setIsCorrect(isCorrect)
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
        CmsExamPaperDO paper = selectPaperById(reqVO.getPaperId());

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

    @Override
    public List<AppPaperReportDetailRespVO> generatePaperReportDetail(AppGenerateReportReqVO reqVO) {
        // 验证试卷是否存在
        CmsExamPaperDO paper = selectPaperById(reqVO.getPaperId());

        // 获取用户答题记录并转换为Map便于查询
        List<MemberPaperAnswerDO> answers = memberPaperAnswerMapper.selectList(
                new LambdaQueryWrapperX<MemberPaperAnswerDO>()
                        .eq(MemberPaperAnswerDO::getPaperId, reqVO.getPaperId())
                        .eq(MemberPaperAnswerDO::getUserId, reqVO.getUserId()));
        Map<Long, MemberPaperAnswerDO> answerMap = answers.stream()
                .collect(Collectors.toMap(MemberPaperAnswerDO::getQuestionId, a -> a));

        // 获取试卷所有题目并按内容ID分组（处理父子题结构）
        List<QuestionWithAnswerVO> allQuestions = examPaperQuestionMapper.selectQuestionsByPaperId(reqVO.getPaperId());
        Map<Long, List<QuestionWithAnswerVO>> questionMap = allQuestions.stream()
                .collect(Collectors.groupingBy(
                        QuestionWithAnswerVO::getContentId,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));
        // 处理题目与答案的关联，构建包含子题的题目列表
        List<AppPaperReportDetailRespVO.AppQuestionWithAnswerVO> processedQuestions  = questionMap.values().stream()
                .map(list -> processQuestionGroup(list, answerMap))
                .toList();

        // 按题型分组
        Map<Integer, List<AppPaperReportDetailRespVO.AppQuestionWithAnswerVO>> questionsByType = processedQuestions.stream()
                .collect(Collectors.groupingBy(AppPaperReportDetailRespVO.AppQuestionWithAnswerVO::getType));

        // 构建题型分布映射
        Map<Integer, PaperTypeDistributionDTO> typeDistributionMap = paper.getTypeDistribution().stream()
                .collect(Collectors.toMap(PaperTypeDistributionDTO::getType, dto -> dto));

        // 转换为最终响应VO列表
        return questionsByType.entrySet().stream()
                .map(entry -> buildReportDetailVO(entry, typeDistributionMap))
                .collect(Collectors.toList());
    }


    /**
     * 处理题目组，关联答案并构建包含子题的结构
     */
    private AppPaperReportDetailRespVO.AppQuestionWithAnswerVO processQuestionGroup(List<QuestionWithAnswerVO> questionGroup,
                                                                                    Map<Long, MemberPaperAnswerDO> answerMap) {
        // 转换为响应VO
        List<QuestionWithAnswerVO> questionVOs =
                BeanUtils.toBean(questionGroup, QuestionWithAnswerVO.class);

        // 关联用户答案
        questionVOs.forEach(questionVO -> {
            MemberPaperAnswerDO answer = answerMap.get(questionVO.getId());
            if (answer != null) {
                questionVO.setUserAnswer(answer.getUserAnswer())
                        .setIsCorrect(answer.getIsCorrect())
                        .setScore(answer.getScore());
            }
        });

        // 第一个作为父题，包含所有子题
        AppPaperReportDetailRespVO.AppQuestionWithAnswerVO parentQuestion = BeanUtils.toBean(questionVOs.getFirst(), AppPaperReportDetailRespVO.AppQuestionWithAnswerVO.class);
        parentQuestion.setQuestionList(questionVOs);

        return parentQuestion;
    }

    /**
     * 构建报告详情VO
     */
    private AppPaperReportDetailRespVO buildReportDetailVO(
            Map.Entry<Integer, List<AppPaperReportDetailRespVO.AppQuestionWithAnswerVO>> entry,
            Map<Integer, PaperTypeDistributionDTO> typeDistributionMap) {

        Integer questionType = entry.getKey();
        List<AppPaperReportDetailRespVO.AppQuestionWithAnswerVO> questions = entry.getValue();

        AppPaperReportDetailRespVO reportVO = new AppPaperReportDetailRespVO();
        PaperTypeDistributionDTO distributionDTO = typeDistributionMap.get(questionType);

        if(distributionDTO != null){
            reportVO.setScore(distributionDTO.getScore())
                    .setTypeName(distributionDTO.getDisplayName());
        }
        reportVO.setType(questionType)
                .setTotal(questions.size())
                .setQuestions(questions);
        return reportVO;
    }



    private CmsExamPaperDO selectPaperById(Long paperId) {
        CmsExamPaperDO paper = examPaperMapper.selectById(paperId);
        if (paper == null) {
            throw exception(EXAM_PAPER_NOT_EXISTS);
        }
        return paper;
    }


}
