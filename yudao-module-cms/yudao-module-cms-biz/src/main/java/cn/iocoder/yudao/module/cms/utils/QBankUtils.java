package cn.iocoder.yudao.module.cms.utils;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.TagExamInfoVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.subject.CmsSubjectDO;
import cn.iocoder.yudao.module.cms.enums.CmsQuestionPatternEnum;
import cn.iocoder.yudao.module.cms.fixed.dict.QuestionType;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author Lilia
 * @Description 题库 工具类
 * @date 2025/10/29 16:48
 **/
public class QBankUtils {

    /**
     * 生成内容标题（提取重复逻辑）
     */
    public static String generateContentTitle(List<CmsQuestionDO> questionList) {
        if (CollUtil.isEmpty(questionList)) {
            return null;
        }
        String rawTitle;
        CmsQuestionDO question = questionList.getFirst();
        if (CmsQuestionPatternEnum.COMPOSITE.getCode().equals(question.getType())) {
            // 多题场景：取题目的父题
            rawTitle = Jsoup.parse(question.getParentQuestion()).text();
        } else {
            // 单题场景：取题目内容
            rawTitle = Jsoup.parse(question.getContent()).text();
        }
        return StrUtils.truncate(rawTitle);
    }


    public static TagExamInfoVO buildTagExamInfoVO(CmsSubjectDO subject, Map<Long, CmsColumnDO> catalogMap, CmsColumnService catalogService) {
        TagExamInfoVO vo = new TagExamInfoVO();
        vo.setId(subject.getId());
        vo.setSubject(StringUtils.isNotBlank(subject.getAliasName()) ? subject.getAliasName() : subject.getName());
        // 设置考试名称
        //Optional.ofNullable(subject.getCategoryIds())
        //        .filter(CollUtil::isNotEmpty)
        //        .map(ids -> catalogMap.get(ids.getFirst()))
        //        .map(CmsColumnDO::getName)
        //        .ifPresent(vo::setName);

        List<Long> categoryIds = subject.getCategoryIds();
        if (CollUtil.isNotEmpty(categoryIds)) {
            Long firstId = categoryIds.getFirst();
            CmsColumnDO column = catalogMap.get(firstId);
            if (column != null ) {
                vo.setName(column.getName());

                String parentList = column.getParentList();
                if(StringUtils.isNotBlank(parentList)){
                    String[] parentIds = parentList.split(":");
                    if(parentIds.length > 1){
                        Long parentId = Long.valueOf(parentIds[0]);
                        CmsColumnDO parentColumn = catalogService.getCatalog(parentId);
                        if(parentColumn != null){
                            vo.setCategory(parentColumn.getName());
                        }
                    }
                }
            }
        }


        // 设置考试属性
        Optional.ofNullable(subject.getProperties()).ifPresent(props -> {
            vo.setExamTime(props.getExamTime());
            vo.setScoreTime(props.getScoreTime());
            vo.setRegisterTime(props.getRegisterTime());
            vo.setCondition(props.getCondition());

            // 设置题目信息
            List<TagExamInfoVO.Property> questionInfo = Optional.ofNullable(props.getQuestionInfo())
                    .orElse(Collections.emptyList())
                    .stream()
                    .map(property -> {
                        TagExamInfoVO.Property newProp = new TagExamInfoVO.Property();
                        newProp.setCount(property.getCount());
                        newProp.setScore(property.getScore());
                        newProp.setType(property.getType() != null ? QuestionType.getLabel(property.getType()) : null);
                        return newProp;
                    })
                    .collect(Collectors.toList());

            vo.setQuestionInfo(questionInfo);
        });

        return vo;
    }


    public static List<TagExamInfoVO> filterLatestByName(List<TagExamInfoVO> list) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime today = LocalDateTime.now();

        // 预处理：过滤出 examTime 不为空且早于 today 的，加一年并设置回对象
        List<TagExamInfoVO> adjustedList = list.stream()
                .map(e -> {
                    try {
                        if (e.getExamTime() != null) {
                            LocalDateTime original = LocalDateTime.parse(e.getExamTime(), formatter);
                            if (original.isBefore(today)) {
                                // 加一年并更新对象（如不想改原对象，可克隆一份）
                                LocalDateTime updated = original.plusYears(1);
                                e.setExamTime(updated.format(formatter));
                                return e;
                            }
                        }
                    } catch (DateTimeParseException ignore) {}
                    return null;
                })
                .filter(Objects::nonNull)
                .toList();

        // 按 name 分组，取最早的一条（基于加一年后的时间）
        return new ArrayList<>(adjustedList.stream()
                .collect(Collectors.groupingBy(TagExamInfoVO::getName,
                        Collectors.collectingAndThen(
                                Collectors.minBy(Comparator.comparing(e ->
                                        LocalDateTime.parse(e.getExamTime(), formatter))),
                                optional -> optional.orElse(null)
                        )
                ))
                .values());
    }
}
