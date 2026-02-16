package cn.iocoder.yudao.module.cms.service.content.question;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.question.CmsQuestionPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.CmsSubjectTreeVO;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.CmsSubjectWithChapterVO;
import cn.iocoder.yudao.module.cms.controller.app.content.qBank.vo.*;
import cn.iocoder.yudao.module.cms.controller.app.qBank.vo.AppSimpleQuestionRespVO;
import cn.iocoder.yudao.module.cms.dal.dao.BCmsQuestionDAO;
import cn.iocoder.yudao.module.cms.dal.dao.CmsQuestionDAO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentAssignDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.BCmsQuestionDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.subject.CmsSubjectDO;
import cn.iocoder.yudao.module.cms.dal.dto.PaperTypeDistributionDTO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentAssignMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.question.BCmsQuestionMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.question.CmsQuestionMapper;
import cn.iocoder.yudao.module.cms.fixed.dict.QuestionType;
import cn.iocoder.yudao.module.cms.mq.producer.CmsElasticProducer;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.content.impl.QuestionContent;
import cn.iocoder.yudao.module.cms.service.subject.CmsSubjectService;
import cn.iocoder.yudao.module.cms.utils.CmsCommonUtils;
import cn.iocoder.yudao.module.cms.utils.QBankUtils;
import cn.iocoder.yudao.module.member.dal.dataobject.qBank.mistakes.CmsExamMistakesDO;
import cn.iocoder.yudao.module.member.service.qBank.mistakes.CmsExamMistakesService;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.PARAMS_NOT_EXISTS;

/**
 * 考试类信息主表 Service 实现类
 *
 * @author Lilia
 */
@Slf4j
@Service
@Validated
@RequiredArgsConstructor
public class CmsQuestionServiceImpl implements CmsQuestionService {

    private final BCmsQuestionDAO backupDAO;

    private final CmsQuestionMapper questionMapper;

    private final BCmsQuestionMapper bQuestionMapper;

    private final CmsSubjectService cmsSubjectService;

    private final CmsContentAssignMapper cmsContentAssignMapper;

    private final CmsElasticProducer elasticProducer;

    private final CmsExamMistakesService cmsExamMistakesService;

    private final CmsColumnService catalogService;

    private final ClassificationCompleter classificationCompleter;


    @Override
    public CmsQuestionDAO dao() {
        return new CmsQuestionDAO(questionMapper, bQuestionMapper, backupDAO);
    }

    @Override
    public List<CmsClassificationsRespVO> getClassifications(Long contentId) {

        List<CmsClassificationsReqVO> classificationsVO = getClassificationInfo(contentId);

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

    @Override
    public List<CmsClassificationsReqVO> getClassificationInfo(Long contentId) {
        List<CmsContentAssignDO> list = cmsContentAssignMapper.selectList(CmsContentAssignDO::getInfoId, contentId);
        return BeanUtils.toBean(list, CmsClassificationsReqVO.class);
    }


    @Override
    public List<CmsQuestionDO> getQuestionList(Long contentId) {
        return questionMapper.selectList(CmsQuestionDO::getContentId, contentId);
    }

    @Override
    public List<CmsQuestionDO> getQuestionList(Set<Long> contentIds) {
        return questionMapper.selectList(CmsQuestionDO::getContentId, contentIds);
    }

    @Override
    public PageResult<CmsQuestionDO> getQuestionList(CmsQuestionPageReqVO reqVO) {

        Page<Long> page = new Page<>(reqVO.getPageNo(), reqVO.getPageSize());
        IPage<Long> idPage = questionMapper.selectPagedContentIds(page, reqVO);
        if (CollUtil.isEmpty(idPage.getRecords())) {
            return new PageResult<>(Collections.emptyList(), 0L);
        }

        List<CmsQuestionDO> list = questionMapper.selectList(
                new LambdaQueryWrapperX<CmsQuestionDO>()
                        .in(CmsQuestionDO::getId, idPage.getRecords())
                        .orderByDesc(CmsQuestionDO::getContentId)
        );
        return new PageResult<>(list, idPage.getTotal());
    }

    private void addValueIfPositive(Long id, String prefix, String name, List<String> value) {
        if (id > 0) {
            value.add(prefix + ":" + id + ":" + name);
        }
    }


    // 指纹生成
    @Override
    public void setQuestionFingerprint(CmsQuestionDO question) {
        Map<String, String> optionsMap = question.getOptions();
        String options = "";

        if (optionsMap != null && !optionsMap.isEmpty()) {
            options = optionsMap.entrySet().stream()
                    .map(entry -> entry.getKey() + "." + entry.getValue())
                    .collect(Collectors.joining(";"));
        }

        String text = question.getContent() + options;
        question.setFingerprint(CmsCommonUtils.getFingerprint(text));
    }

    @Override
    public List<CmsQuestionDO> getQuestionListByQuery(LambdaQueryWrapperX<CmsQuestionDO> query) {
        return questionMapper.selectList(query);
    }

    @Override
    public void updateDuplicationStatus(List<Long> ids) {
        questionMapper.updateDuplicationStatus(ids, 1);
        elasticProducer.sendAfterQuestionUpdateMessage(ids, ServletUtils.getCurrentSite());
    }

    @Override
    public Map<Long, List<CmsClassificationsRespVO>> getClassificationsMap(Set<Long> contentIds) {
        if (CollUtil.isEmpty(contentIds)) {
            return Collections.emptyMap();
        }

        List<CmsContentAssignDO> assignDOList = cmsContentAssignMapper.selectList(
                new LambdaQueryWrapperX<CmsContentAssignDO>()
                        .in(CmsContentAssignDO::getInfoId, contentIds)
        );

        // 提取所有 categoryId
        Set<Long> categoryIds = assignDOList.stream()
                .map(CmsContentAssignDO::getCategoryId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<Long, List<CmsSubjectTreeVO>> subjectTreeMap = cmsSubjectService.getSubjectTreeMap(categoryIds);

        return assignDOList.stream()
                .collect(Collectors.groupingBy(
                        CmsContentAssignDO::getInfoId,
                        Collectors.mapping(assign -> {
                                    CmsClassificationsReqVO c = BeanUtils.toBean(assign, CmsClassificationsReqVO.class);
                                    List<String> value = new ArrayList<>();

                                    addValueIfPositive(c.getSubjectId(), "subject", c.getSubjectName(), value);
                                    addValueIfPositive(c.getChapterId(), "chapter", c.getChapterName(), value);
                                    addValueIfPositive(c.getSectionId(), "section", c.getSectionName(), value);

                                    return new CmsClassificationsRespVO()
                                            .setValue(value)
                                            .setCategoryId(c.getCategoryId())
                                            .setCategoryName(c.getCategoryName())
                                            .setSubjectTree(subjectTreeMap.getOrDefault(c.getCategoryId(), Collections.emptyList()));
                                }, Collectors.toList()
                        )
                ));
    }


    @Override
    public PageResult<CmsQuestionDO> getQuestionPage(CmsQuestionPageReqVO reqVO) {
        return questionMapper.selectPage(reqVO);
    }

    @Override
    public PageResult<CmsQuestionDO> getQuestionRecyclePage(CmsQuestionPageReqVO reqVO) {
        PageResult<BCmsQuestionDO> page = dao().getBackupMapper().selectPage(reqVO);
        return BeanUtils.toBean(page, CmsQuestionDO.class);
    }

    @Override
    public void deleteClassifications(Long contentId) {
        cmsContentAssignMapper.delete(CmsContentAssignDO::getInfoId, contentId);
    }

    @Override
    public Map<Long, List<CmsQuestionDO>> selectQuestions(AppCmsQuestionReqVO reqVO) {
        // 1. 获取所有符合条件的 contentId（可能很大）
        List<Long> selectedContentIds = selectQuestionContentIds(reqVO);
        if (selectedContentIds.isEmpty()) {
            return null;
        }
        // 2：查出这些 contentId 对应的题目列表
        List<CmsQuestionDO> questionList = questionMapper.selectList(
                new LambdaQueryWrapperX<CmsQuestionDO>()
                        .in(CmsQuestionDO::getContentId, selectedContentIds)
        );
        // 3：按 contentId 分组，保持顺序
        return questionList.stream()
                .collect(Collectors.groupingBy(
                        CmsQuestionDO::getContentId,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));
    }


    @Override
    public List<AppCmsQuestionRespVO> getPracticeQuestions(AppCmsQuestionReqVO reqVO) {

        Map<Integer, PaperTypeDistributionDTO> typeDistributionMap = new HashMap<>();
        if (IdUtils.validate(reqVO.getSubjectId())) {
            CmsSubjectDO subject = cmsSubjectService.getSubjects(reqVO.getSubjectId());
            CmsSubjectWithChapterVO.SubjectInfo properties = subject.getProperties();
            if (properties != null) {
                typeDistributionMap = properties.getQuestionInfo().stream()
                        .collect(Collectors.toMap(PaperTypeDistributionDTO::getType, dto -> dto));
            }
        }

        // 1. 获取所有符合条件的 contentId（可能很大）
        List<Long> selectedContentIds = selectQuestionContentIds(reqVO);
        if (selectedContentIds.isEmpty()) {
            return Collections.emptyList();
        }


        // 2：查出这些 contentId 对应的题目列表
        List<CmsQuestionDO> questionList = questionMapper.selectList(
                new LambdaQueryWrapperX<CmsQuestionDO>()
                        .in(CmsQuestionDO::getContentId, selectedContentIds)
                        .orderByAsc(CmsQuestionDO::getType)
        );

        // 3：按 contentId 分组，保持顺序
        Map<Long, List<CmsQuestionDO>> questionMap = questionList.stream()
                .collect(Collectors.groupingBy(
                        CmsQuestionDO::getContentId,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        // 4：组装返回对象，顺序与 contentIds 保持一致
        List<AppCmsQuestionRespVO> respVOS = new ArrayList<>(selectedContentIds.size());
        for (Long contentId : selectedContentIds) {
            List<CmsQuestionDO> questions = questionMap.get(contentId);
            if (questions == null || questions.isEmpty()) {
                continue;
            }

            AppCmsQuestionRespVO vo = BeanUtils.toBean(questions.get(0), AppCmsQuestionRespVO.class);
            PaperTypeDistributionDTO property = typeDistributionMap.get(vo.getType());
            if (property != null) {
                vo.setTypeName(property.getDisplayName());
            }
            vo.setQuestionList(BeanUtils.toBean(questions, AppQuestionVO.class));
            respVOS.add(vo);
        }
        // 5：按题目类型（type）升序排序结果列表
        respVOS.sort(Comparator.comparingInt(AppCmsQuestionRespVO::getType));
        return respVOS;
    }

    @Override
    public List<AppWrongQuestionRespVO> getWrongQuestionList(AppCmsQuestionReqVO reqVO) {
        // 1. 获取所有符合条件的 contentId（可能很大）
        List<Long> selectedContentIds = selectQuestionContentIds(reqVO);
        if (selectedContentIds.isEmpty()) {
            return Collections.emptyList();
        }
        // 2：查出这些 contentId 对应的题目列表
        List<CmsQuestionDO> questionList = questionMapper.selectList(
                new LambdaQueryWrapperX<CmsQuestionDO>()
                        .select(CmsQuestionDO::getId,
                                CmsQuestionDO::getContentId,
                                CmsQuestionDO::getType,
                                CmsQuestionDO::getContent,
                                CmsQuestionDO::getDifficulty)
                        .in(CmsQuestionDO::getContentId, selectedContentIds)
        );

        Map<Long, CmsQuestionDO> questionMap = questionList.stream()
                .collect(Collectors.toMap(CmsQuestionDO::getId, q -> q));

        Set<Long> ids = questionList.stream().map(CmsQuestionDO::getId).collect(Collectors.toSet());

        List<CmsExamMistakesDO> mistakes = cmsExamMistakesService.selectListByQuestionIds(ids);
        if (mistakes.isEmpty()) {
            return Collections.emptyList();
        }

        // 4：组装返回对象，顺序与 contentIds 保持一致
        List<AppWrongQuestionRespVO> respVOS = new ArrayList<>(selectedContentIds.size());
        for (CmsExamMistakesDO mistake : mistakes) {
            CmsQuestionDO question = questionMap.get(mistake.getQuestionId());
            if (question == null) {
                continue;
            }
            AppWrongQuestionRespVO vo = BeanUtils.toBean(question, AppWrongQuestionRespVO.class);
            vo.setMistakeCount(mistake.getMistakeCount()).setLastReviewTime(mistake.getLastReviewTime());
            respVOS.add(vo);
        }
        return respVOS;

    }

    @Override
    public Long countQuestions(AppCmsQuestionReqVO reqVO) {
        return cmsContentAssignMapper.selectTotalQuestionContentIds(reqVO);
    }

    @Override
    public CmsQuestionDO getQuestionById(Long id) {
        return questionMapper.selectById(id);
    }

    @Override
    public CmsQuestionDO getQuestionForAI(CmsQuestionAIReqVO reqVO) {
        return questionMapper.selectQuestionForAI(reqVO);
    }

    private List<Long> selectQuestionContentIds(AppCmsQuestionReqVO reqVO) {
        // 1. 计算分页参数（页码从1开始）
        int offset = (reqVO.getPageNo() - 1) * reqVO.getPageSize();

        List<Long> pageContentIds;
        if (Boolean.TRUE.equals(reqVO.getRandom())) {
            pageContentIds = cmsContentAssignMapper.selectRandomQuestionContentIds(reqVO, offset);
        } else {
            // 非随机抽题：数据库层按顺序分页查询
            pageContentIds = cmsContentAssignMapper.selectQuestionContentIds(reqVO, offset);
        }


//        List<Long> allContentIds =  cmsContentAssignMapper.selectQuestionContentIds(reqVO);
//        if (allContentIds.isEmpty()) {
//            return Collections.emptyList();
//        }
//        // 如果需要随机抽题
//        List<Long> selectedContentIds;
//        if (Boolean.TRUE.equals(reqVO.getRandom())
//                && reqVO.getAmount() > 0
//                && allContentIds.size() > reqVO.getAmount()) {
//            Collections.shuffle(allContentIds);
//            selectedContentIds = allContentIds.subList(0, reqVO.getAmount());
//        } else if (reqVO.getAmount() > 0 && allContentIds.size() > reqVO.getAmount()) {
//            // 不随机，但需要裁剪数量
//            selectedContentIds = allContentIds.subList(0, reqVO.getAmount());
//        } else {
//            selectedContentIds = allContentIds;
//        }

        return pageContentIds;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveQuestionByAI(CmsQuestionAISaveReqVO reqVO, Long currentSite) {
        // 1. 新增场景处理
        List<CmsClassificationsReqVO> classifications = classificationCompleter.completeClassifications(reqVO.getClassifications());

        if (Boolean.TRUE.equals(reqVO.getIsNewer())) {
            validateAddParams(reqVO);

            addNewQuestion(reqVO, currentSite, classifications);
            return;
        }
        Long contentId = reqVO.getContentId();
        if (CollUtil.isNotEmpty(reqVO.getQuestions()) && reqVO.getQuestions().getFirst() != null) {
            contentId = reqVO.getQuestions().getFirst().getContentId();
        }
        // 2. 处理分类归属
        boolean hasSubject = handleClassifications(classifications, contentId);
        // 3. 处理题目更新
        if (CollUtil.isNotEmpty(reqVO.getQuestions())) {
            // TODO 更新题目 归属问题是新增还是覆盖
            updateExistingQuestions(reqVO, hasSubject, currentSite, contentId, classifications);
            return;
        }
        if(CollUtil.isEmpty(reqVO.getQuestions()) && CollUtil.isEmpty(classifications)){
            throw exception(PARAMS_NOT_EXISTS, "classifications或questions");
        }
    }

    @Override
    public List<AppSimpleQuestionRespVO> getSimpleQuestionsInfo(Integer type, Integer limit, Long siteId) {
        if (type == null) {
            type = 1;
        }

        if(limit == null){
            limit = 15;
        }

        List<AppSimpleQuestionRespVO> resp = cmsContentAssignMapper.selectSimpleQuestuons(limit, type);

        for (AppSimpleQuestionRespVO respVO : resp) {
            String label = QuestionType.getLabel(respVO.getType());
            if (label != null) {
                respVO.setTypeName(label);
            }
        }

        return resp;
    }

    private void updateExistingQuestions(CmsQuestionAISaveReqVO reqVO,
                                         boolean hasSubject,
                                         Long currentSite,
                                         Long contentId,
                                         List<CmsClassificationsReqVO> classifications) {
        List<CmsQuestionDO> questionList = BeanUtils.toBean(reqVO.getQuestions(), CmsQuestionDO.class);
        questionList.forEach(q -> q.setAiHandle(true));
        removeEscapeCharacters(questionList);
        // 构建内容主实体
        CmsContentDO contentEntity = new CmsContentDO();
        contentEntity.setId(contentId);
        contentEntity.setSiteId(currentSite);
        contentEntity.setClassifications(classifications);
        // 执行更新操作
        QuestionContent content = buildQuestionContent(contentEntity, questionList);
        content.update(hasSubject);
    }

    /**
     * 处理分类归属
     */
    private boolean handleClassifications(List<CmsClassificationsReqVO> classifications, Long contentId) {
        // 分类信息为空时，无需处理
        if (CollUtil.isEmpty(classifications)) {
            return false;
        }
        if (contentId == null) {
            throw exception(PARAMS_NOT_EXISTS, "contentId");
        }
        catalogService.handleClassifications(classifications, contentId, true);
        return true;
    }

    private void addNewQuestion(CmsQuestionAISaveReqVO reqVO, Long siteId, List<CmsClassificationsReqVO> classifications) {
        // 构建内容主实体
        CmsContentDO contentEntity = new CmsContentDO();
        contentEntity.setId(IdUtils.getSnowflakeId());
        contentEntity.setSiteId(siteId);
        contentEntity.setClassifications(classifications);
        // 转换题目列表
        List<CmsQuestionDO> questionList = BeanUtils.toBean(reqVO.getQuestions(), CmsQuestionDO.class);
        removeEscapeCharacters(questionList);
        contentEntity.setTitle(QBankUtils.generateContentTitle(questionList));

        QuestionContent content = buildQuestionContent(contentEntity, questionList);
        content.add();
    }

    private void removeEscapeCharacters(List<CmsQuestionDO> questionList) {
        questionList.forEach(q -> {
                    q.setParentQuestion(StrUtils.removeEscapeCharacters(q.getParentQuestion()));
                    q.setContent(StrUtils.removeEscapeCharacters(q.getContent()));
                    q.setAnalysis(StrUtils.removeEscapeCharacters(q.getAnalysis()));
                    q.setAnswer(StrUtils.removeEscapeCharacters(q.getAnswer()));
                    if(CollUtil.isNotEmpty(q.getOptions())){
                        q.getOptions().forEach((k, v) -> q.getOptions().put(k, StrUtils.removeEscapeCharacters(v)));
                    }else{
                        q.setOptions(new HashMap<>());
                    }
                }
        );

    }

    /**
     * 构建QuestionContent对象（提取重复逻辑）
     */
    private QuestionContent buildQuestionContent(CmsContentDO contentEntity, List<CmsQuestionDO> questionList) {
        // 固定AI操作人（可考虑抽为常量）
        AdminUserRespDTO aiOperator = new AdminUserRespDTO().setId(1L).setUsername("ai");

        QuestionContent content = new QuestionContent();
        content.setContentEntity(contentEntity);
        content.setExtendEntity(questionList);
        content.setOperator(aiOperator);
        return content;
    }

    private void validateAddParams(CmsQuestionAISaveReqVO reqVO) {
        // 新增题目
        if (CollUtil.isEmpty(reqVO.getClassifications())) {
            throw exception(PARAMS_NOT_EXISTS, "classifications");
        }
        if (CollUtil.isEmpty(reqVO.getQuestions())) {
            throw exception(PARAMS_NOT_EXISTS, "questions");
        }
    }
}