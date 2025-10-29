package cn.iocoder.yudao.module.cms.service.content.exam;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsExamDeleteReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.CmsSubjectTreeVO;
import cn.iocoder.yudao.module.cms.controller.app.content.qBank.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsExamDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.paper.CmsExamPaperDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.paper.CmsExamPaperQuestionDO;
import cn.iocoder.yudao.module.cms.dal.dto.PaperTypeDistributionDTO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsExamMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.paper.CmsExamPaperMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.paper.CmsExamPaperQuestionMapper;
import cn.iocoder.yudao.module.cms.enums.CmsExamPaperTypeEnum;
import cn.iocoder.yudao.module.cms.service.content.question.CmsQuestionService;
import cn.iocoder.yudao.module.cms.service.subject.CmsSubjectService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.CONTENT_NOT_EXISTS;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.EXAM_PAPER_NOT_EXISTS;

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
            req.setType(type).setRandom(true).setPageSize(count);
            Map<Long, List<CmsQuestionDO>> questionsMap = questionService.selectQuestions(req);
            if (questionsMap == null || questionsMap.isEmpty()) {
                continue;
            }
            for (Map.Entry<Long, List<CmsQuestionDO>> entry1 : questionsMap.entrySet()) {
                List<CmsQuestionDO> questions = entry1.getValue();
                if (questions.isEmpty()) {
                    continue;
                }

                AppExamPaperRespVO.QuestionDTO questionDTO = BeanUtils.toBean(questions.get(0), AppExamPaperRespVO.QuestionDTO.class);
                questionDTO.setQuestionList(BeanUtils.toBean(questions, AppQuestionVO.class));
                questionDTO.setScore(property.getScore() != null
                        ? property.getScore()
                        : property.getTotalScore().divide(BigDecimal.valueOf(property.getCount()),1, RoundingMode.HALF_UP));
                questionDTO.setSort(order++);
                questionDTO.setTypeName(property.getDisplayName());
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
        CmsExamPaperDO paper = selectPaperById(paperId);

        List<QuestionWithAnswerVO> flatList = examPaperQuestionMapper.selectQuestionsByPaperId(paperId);

        Map<Long, List<QuestionWithAnswerVO>> questionMap = flatList.stream()
                .collect(Collectors.groupingBy(
                        QuestionWithAnswerVO::getContentId,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));
        List<AppExamPaperRespVO.QuestionDTO> questions = questionMap.values().stream()
                .map(list -> {
                    List<AppQuestionVO> subList = BeanUtils.toBean(list, AppQuestionVO.class);
                    // list 里第一个是父题
                    AppExamPaperRespVO.QuestionDTO parent = BeanUtils.toBean(list.get(0), AppExamPaperRespVO.QuestionDTO.class);
                    parent.setQuestionList(subList);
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




    private CmsExamPaperDO selectPaperById(Long paperId) {
        CmsExamPaperDO paper = examPaperMapper.selectById(paperId);
        if (paper == null) {
            throw exception(EXAM_PAPER_NOT_EXISTS);
        }
        return paper;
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