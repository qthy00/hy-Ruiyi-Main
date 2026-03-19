package cn.iocoder.yudao.module.cms.service.content.examQuestionUnchecked;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked.vo.CmsExamQuestionUncheckedPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked.vo.CmsExamQuestionUncheckedRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.question.CmsQuestionCheckDTO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.content.impl.QuestionContent;
import cn.iocoder.yudao.module.cms.service.content.impl.QuestionContentType;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.google.common.base.CaseFormat;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.examQuestionUnchecked.CmsExamQuestionUncheckedDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.content.examQuestionUnchecked.CmsExamQuestionUncheckedMapper;

import java.util.*;
import java.util.stream.Collectors;
import java.lang.reflect.Field;
import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;
import static cn.iocoder.yudao.module.cms.utils.CmsQuestionPatternUtil.getCodeByPatternName;

/**
 * 试题-待确认答案表（采集数据） Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
@RequiredArgsConstructor
public class CmsExamQuestionUncheckedServiceImpl implements CmsExamQuestionUncheckedService {

    private static final String ARCHIVE_COLUMNS = buildColumnsCached();

    private final CmsExamQuestionUncheckedMapper examQuestionUncheckedMapper;

    private final CmsContentService contentService;

    @Override
    public void handleUncheckedBatch(CmsQuestionCheckDTO reqVO, Long siteId, AdminUserRespDTO user) {
        int count = 1;
        while (true) {
            Set<Long> archiveIds = new HashSet<>();
            List<CmsExamQuestionUncheckedDO> batch = getUncheckedList(reqVO, count);
            if (CollUtil.isEmpty(batch)) {
                break;
            }
            // 有 parentId 且 > 0 的按 parentId 分组 (复合题)
            Map<Long, List<CmsExamQuestionUncheckedDO>> groupedByParentId = batch.stream()
                    .filter(item -> item.getParentId() != null && item.getParentId() > 0)
                    .collect(Collectors.groupingBy(CmsExamQuestionUncheckedDO::getParentId));
            // parentId 为 null 或 0 的单独一组
            List<CmsExamQuestionUncheckedDO> noParentList = batch.stream()
                    .filter(item -> item.getParentId() == null || item.getParentId() == 0)
                    .toList();
            // 处理无父级题目
            for (CmsExamQuestionUncheckedDO single : noParentList) {
                buildAndAddQuestion(List.of(single), reqVO, siteId, user);
                archiveIds.add(single.getId());
            }
            // 处理复合题（按 parentId 分组）
            for (Map.Entry<Long, List<CmsExamQuestionUncheckedDO>> entry : groupedByParentId.entrySet()) {
                List<CmsExamQuestionUncheckedDO> children =
                        examQuestionUncheckedMapper.selectList(CmsExamQuestionUncheckedDO::getParentId, entry.getKey());
                if (CollUtil.isNotEmpty(children)) {
                    buildAndAddQuestion(children, reqVO, siteId, user);
                }
                Set<Long> childrenIds = children.stream().map(CmsExamQuestionUncheckedDO::getId).collect(Collectors.toSet());
                archiveIds.addAll(childrenIds);
            }

            archiveBatch(new ArrayList<>(archiveIds));
            count++;
        }
    }

    private List<CmsExamQuestionUncheckedDO> getUncheckedList(CmsQuestionCheckDTO reqVO, int count) {
        if ("all".equals(reqVO.getRange())) {
            CmsExamQuestionUncheckedPageReqVO pageReqVO = new CmsExamQuestionUncheckedPageReqVO();
            pageReqVO.setPageNo(1);
            pageReqVO.setPageSize(1000);
            return examQuestionUncheckedMapper.selectPage(pageReqVO).getList();
        } else if (CollUtil.isNotEmpty(reqVO.getIds()) && count == 1) {
            return examQuestionUncheckedMapper.selectList(CmsExamQuestionUncheckedDO::getId, reqVO.getIds());
        }
        return List.of();
    }

    private void buildAndAddQuestion(List<CmsExamQuestionUncheckedDO> sourceList,
                                    CmsQuestionCheckDTO reqVO,
                                    Long siteId,
                                    AdminUserRespDTO user) {
        QuestionContent content = bulidQuestionContent(sourceList, reqVO.getClassifications(),
                siteId, user, reqVO.getSourceType());
        if (content != null) {
            contentService.addContent(content);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteContent(List<Long> ids) {
        if(ids.isEmpty()) return;
        examQuestionUncheckedMapper.deleteByIds(ids);
        // 归档
        archiveBatch(ids);
    }

    @Override
    public CmsExamQuestionUncheckedRespVO getExamQuestionUnchecked(Long id) {
        // 查询
        CmsExamQuestionUncheckedDO uncheckedDO = examQuestionUncheckedMapper.selectById(id);
        return getExamQuestionUncheckedRespVO(uncheckedDO);
    }

    private CmsExamQuestionUncheckedRespVO getExamQuestionUncheckedRespVO(CmsExamQuestionUncheckedDO uncheckedDO) {
        if(uncheckedDO == null) return null;
        // 转换成响应VO
        CmsExamQuestionUncheckedRespVO respVO = BeanUtils.toBean(uncheckedDO, CmsExamQuestionUncheckedRespVO.class);
        respVO.setPattern(getCodeByPatternName(respVO.getType()));
        // 判断是否为复合题
        if (IdUtils.validate(uncheckedDO.getParentId())) {
            respVO.setPattern(8);
            // 查询复合题
            List<CmsExamQuestionUncheckedDO> uncheckedList = examQuestionUncheckedMapper.selectListByParentId(uncheckedDO.getParentId());
            List<CmsExamQuestionUncheckedRespVO> children = BeanUtils.toBean(uncheckedList, CmsExamQuestionUncheckedRespVO.class);
            for (CmsExamQuestionUncheckedRespVO child : children) {
                child.setPattern(getCodeByPatternName(child.getType()));
                child.setParentSonType(getCodeByPatternName(child.getParentSonPattern()));
            }
            respVO.setQuestionList(children);
        }
        return respVO;
    }

    @Override
    public CmsExamQuestionUncheckedRespVO getExamQuestionUncheckedOneMore(Long id, String type) {
        if (!"next".equals(type) && !"prev".equals(type)) {
            throw new IllegalArgumentException("Invalid type: " + type + ". Expected 'next' or 'prev'.");
        }

        LambdaQueryWrapper<CmsExamQuestionUncheckedDO> queryWrapper = new LambdaQueryWrapperX<>();
        if ("next".equals(type)) {
            queryWrapper.gt(CmsExamQuestionUncheckedDO::getId, id)
                    .orderByAsc(CmsExamQuestionUncheckedDO::getId);
        } else {
            queryWrapper.lt(CmsExamQuestionUncheckedDO::getId, id)
                    .orderByDesc(CmsExamQuestionUncheckedDO::getId);
        }

        queryWrapper.last("LIMIT 1");
        CmsExamQuestionUncheckedDO one = examQuestionUncheckedMapper.selectOne(queryWrapper);
        if (one == null) {
            return null;
        }
        return getExamQuestionUncheckedRespVO(one);
    }



    @Override
    public PageResult<CmsExamQuestionUncheckedDO> getExamQuestionUncheckedPage(CmsExamQuestionUncheckedPageReqVO pageReqVO) {
        return examQuestionUncheckedMapper.selectPage(pageReqVO);
    }



    @Override
    @Transactional(rollbackFor = Exception.class)
    public void archive(List<CmsQuestionDO> questionList) {

        List<Long> ids = questionList.stream().map(CmsQuestionDO::getUncheckId).collect(Collectors.toList());
        List<CmsExamQuestionUncheckedDO> list = examQuestionUncheckedMapper.selectByIds(ids);
        // 校验存在
        Set<Long> foundIds = list.stream().map(CmsExamQuestionUncheckedDO::getId).collect(Collectors.toSet());
        List<Long> notFound = ids.stream().filter(id -> !foundIds.contains(id)).toList();
        if (!notFound.isEmpty()) {
            throw exception(EXAM_QUESTION_UNCHECKED_NOT_FOUND, "未找到 ID：" + notFound);
        }

        Map<Long, String> answerMap = questionList.stream()
                .collect(Collectors.toMap(CmsQuestionDO::getUncheckId, CmsQuestionDO::getAnswer));
        // 更新
        for (CmsExamQuestionUncheckedDO uncheckedDO : list) {
            uncheckedDO.setIsChecked(true);
            uncheckedDO.setAnswer(answerMap.get(uncheckedDO.getId()));
        }

        examQuestionUncheckedMapper.updateBatch(list);
        // 归档
        List<Long> archiveIds = new ArrayList<>(foundIds);
        archiveBatch(archiveIds);
    }

    private void archiveBatch(List<Long> archiveIds) {
        // 归档
        examQuestionUncheckedMapper.archiveBatch(archiveIds, ARCHIVE_COLUMNS);
        //删除原记录
        examQuestionUncheckedMapper.deleteCompletely(archiveIds);
    }

    private QuestionContent bulidQuestionContent(List<CmsExamQuestionUncheckedDO> uncheckedList,
                                                 List<CmsClassificationsReqVO> classifications,
                                                 Long siteId,
                                                 AdminUserRespDTO user,
                                                 Integer sourceType) {
        if(CollUtil.isEmpty(uncheckedList)) return null;

        boolean isCompound = uncheckedList.size() > 1;

        CmsExamQuestionUncheckedDO unchecked  = uncheckedList.getFirst();

        String title = Jsoup.parse(unchecked.getContent()).text();
        if(isCompound){
            title = Jsoup.parse(unchecked.getParentQuestion()).text();
        }

        CmsContentDO contentEntity = new CmsContentDO();
        contentEntity.setId(IdUtils.getSnowflakeId());
        contentEntity.setTitle(StrUtils.truncate(title));
        contentEntity.setContentType(QuestionContentType.ID);
        contentEntity.setSiteId(siteId);
        contentEntity.setClassifications(classifications);
        List<CmsQuestionDO> questionList = new ArrayList<>();

        for (CmsExamQuestionUncheckedDO exam : uncheckedList) {
            CmsQuestionDO question = new CmsQuestionDO();
            question.setId(IdUtils.getSnowflakeId());
            question.setContentId(contentEntity.getId());
            question.setSiteId(siteId);
            question.setType(getCodeByPatternName(exam.getType()));
            question.setSourceType(sourceType);
            question.setDifficulty(exam.getDifficulty());
            question.setContent(exam.getContent());
            question.setAnswer(exam.getAnswerAcq());
            question.setAnalysis(exam.getAnswerAnaly());
            question.setPoint(exam.getAnswerPoint());
            question.setOrigin(exam.getOrigin());
            question.setParentId(0L);
            question.setYear(exam.getQuestionYear());

            if(isCompound){
                question.setParentId(contentEntity.getId());
                question.setParentQuestion(exam.getParentQuestion());
                question.setParentSonType(getCodeByPatternName(exam.getParentSonPattern()));
                question.setParentSonOrder(exam.getParentSonOrder());
            }

            String optionBox = exam.getOptionBox();
            if (StringUtils.isNotEmpty(optionBox)) {
                Map<String, String> newOption = new HashMap<>();
                String[] options = optionBox.split("###");
                for (String option : options) {
                    String[] split = option.split("．");
                    if (split.length == 2) {
                        newOption.put(split[0], split[1].trim());
                    }else{
                        newOption.put(option, "该选项有误，请联系管理员");
                    }
                }
                question.setOptions(newOption);
            }
            questionList.add(question);
        }


        QuestionContent content = new QuestionContent();
        content.setContentEntity(contentEntity);
        content.setExtendEntity(questionList);
        content.setOperator(user);

        return content;
    }

    private static String buildColumnsCached() {
        Field[] fields = CmsExamQuestionUncheckedDO.class.getDeclaredFields();
        return Arrays.stream(fields)
                .map(Field::getName)
                .filter(name -> !"serialVersionUID".equals(name) && !"id".equals(name))
                .map(name -> CaseFormat.LOWER_CAMEL.to(CaseFormat.LOWER_UNDERSCORE, name))
                .collect(Collectors.joining(", "));
    }
}