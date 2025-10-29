package cn.iocoder.yudao.module.cms.member.service.qBank.mistakes;

import cn.iocoder.yudao.module.cms.controller.app.content.qBank.vo.AppCmsQuestionReqVO;
import cn.iocoder.yudao.module.cms.controller.app.content.qBank.vo.AppWrongQuestionRespVO;
import cn.iocoder.yudao.module.cms.member.controller.app.qBank.mistake.vo.AppMistakeStatsRespVO;
import cn.iocoder.yudao.module.cms.service.content.question.CmsQuestionService;
import cn.iocoder.yudao.module.member.dal.mysql.qBank.mistakes.CmsExamMistakesMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 用户错题记录 Service 实现类
 *
 * @author 叶福东
 */
@Service
@Validated
public class QBankMemberMistakesServiceImpl implements QBankMemberMistakesService {

    @Resource
    private CmsQuestionService questionService;

    @Resource
    private CmsExamMistakesMapper cmsExamMistakesMapper;


    @Override
    public AppMistakeStatsRespVO getMistakeStats(Long userId, Long categoryId) {
        AppMistakeStatsRespVO respVO = new AppMistakeStatsRespVO();

        AppCmsQuestionReqVO reqVO = new AppCmsQuestionReqVO()
                .setCategoryId(categoryId).setStatus(13).setUid(userId);
        Long total = questionService.countQuestions(reqVO);
        // 1. 总错题数
        respVO.setTotalCount(total);
        List<AppWrongQuestionRespVO> list = questionService.getWrongQuestionList(reqVO);
        Map<Integer, List<AppWrongQuestionRespVO>> typeGroup = list.stream().collect(
                Collectors.groupingBy(AppWrongQuestionRespVO::getType)
        );
        respVO.setTypeStats(typeGroup.entrySet().stream().map(entry -> {
            AppMistakeStatsRespVO.QuestionTypeStat stat = new AppMistakeStatsRespVO.QuestionTypeStat();
            stat.setQuestionType(entry.getKey());
            stat.setCount(entry.getValue().size());
            stat.setPercentage(BigDecimal.valueOf(stat.getCount() * 100.0 / total));
            return stat;
        }).collect(Collectors.toList()));

        // 2. 上周 vs 本周
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime weekStart = now.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                .withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime lastWeekStart = weekStart.minusWeeks(1)
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                .withHour(0).withMinute(0).withSecond(0).withNano(0);

        reqVO.setTimes(new LocalDateTime[]{weekStart, now});
        Long thisWeekCount = questionService.countQuestions(reqVO);

        reqVO.setTimes(new LocalDateTime[]{lastWeekStart, weekStart});
        Long lastWeekCount = questionService.countQuestions(reqVO);

        respVO.setCountDiff(thisWeekCount - lastWeekCount);

        // 3. 已掌握
        reqVO.setMastery(true).setTimes(null);
        Long masteredCount = questionService.countQuestions(reqVO);
        respVO.setMasteredCount(masteredCount);

        BigDecimal masteredRate = total == 0 ? BigDecimal.ZERO : BigDecimal.valueOf((masteredCount / total * 100));
        respVO.setMasteredRate(masteredRate);

//        BigDecimal lastWeekMasteredRate = lastWeekCount == 0 ? BigDecimal.ZERO :
//                (mistakesMapper.countMasteredBetween(userId, lastWeekStart, weekStart) * 1.0 / lastWeekCount * 100);
//
//        respVO.setMasteredRateDiff(masteredRate - lastWeekMasteredRate);

        // 4. 正确率（假设从别的表查总答题数）
        reqVO.setMastery(null).setStatus(11);
        Long totalAnswered = questionService.countQuestions(reqVO);
        BigDecimal accuracy = totalAnswered == 0 ?BigDecimal.ZERO : BigDecimal.valueOf(((totalAnswered - total) / totalAnswered * 100));
        respVO.setAccuracy(accuracy);

//        本周正确率
        reqVO.setTimes(new LocalDateTime[]{weekStart, now});
        Long thisWeekAnswered = questionService.countQuestions(reqVO);
        BigDecimal weekAccuracy = thisWeekAnswered == 0 ? BigDecimal.ZERO :
                BigDecimal.valueOf((thisWeekAnswered - thisWeekCount) / thisWeekAnswered * 100);

        reqVO.setTimes(new LocalDateTime[]{lastWeekStart, weekStart});
        Long lastWeekAnswered = questionService.countQuestions(reqVO);

        BigDecimal lastWeekAccuracy = lastWeekAnswered == 0 ? BigDecimal.ZERO :
                BigDecimal.valueOf(((lastWeekAnswered - lastWeekCount) / lastWeekAnswered * 100));

        respVO.setAccuracyDiff(weekAccuracy.subtract(lastWeekAccuracy));

        return respVO;
    }
}