package cn.iocoder.yudao.module.cms.service.content;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked.vo.CmsExamQuestionUncheckedPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.*;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.CmsSubjectTreeVO;
import cn.iocoder.yudao.module.cms.controller.app.question.vo.AppCmsQuestionReqVO;
import cn.iocoder.yudao.module.cms.controller.app.question.vo.AppCmsQuestionRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsQuestionAssignDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.examQuestionUnchecked.CmsExamQuestionUncheckedDO;
import cn.iocoder.yudao.module.cms.dal.mysql.chapter.CmsChapterMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsQuestionAssignMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.examQuestionUnchecked.CmsExamQuestionUncheckedMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.section.CmsSectionMapper;
import cn.iocoder.yudao.module.cms.dal.redis.RedisKeyConstants;
import cn.iocoder.yudao.module.cms.service.cache.CmsCacheService;
import cn.iocoder.yudao.module.cms.service.content.examQuestionUnchecked.CmsExamQuestionUncheckedService;
import cn.iocoder.yudao.module.cms.service.subject.CmsSubjectService;
import cn.iocoder.yudao.module.infra.tools.random.hyId_;
import cn.iocoder.yudao.module.infra.tools.string.SimHashUtil;
import com.alibaba.fastjson.JSON;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.CONTENT_NOT_EXISTS;
import static cn.iocoder.yudao.module.cms.utils.CmsCommonUtils.getTenantId;
import static cn.iocoder.yudao.module.cms.utils.CmsCommonUtils.getUserId;
import static cn.iocoder.yudao.module.cms.utils.CmsQuestionPatternUtil.getCodeByPatternName;

/**
 * 软件类资讯表 - 正常信息 Service 实现类
 *
 * @author 叶福东
 */
@Slf4j
@Service
@Validated
public class CmsContentServiceImpl implements CmsContentService {

    @Resource
    private CmsContentMapper cmsContentMapper;

    @Resource
    private JdbcTemplate jdbcTemplate;

    @Resource
    private CmsSubjectService cmsSubjectService;

    @Resource
    private CmsQuestionAssignMapper cmsQuestionAssignMapper;

    @Resource
    private CmsCacheService cmsCacheService;

    @Resource
    private CmsExamQuestionUncheckedMapper examQuestionUncheckedMapper;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createQuestion(CmsQuestionSaveReqVO createReqVO) throws IllegalAccessException {
        // 插入
        CmsContentDO content = BeanUtils.toBean(createReqVO, CmsContentDO.class);
        String text = createReqVO.getContent() + " " + createReqVO.getOptionBox();
        content.setFingerprint(getFingerprint(text));
        populateCommonFields(content, createReqVO.getClassifications());

        Long id = insertContent(content, createReqVO.getTableName());
        // 关联栏目和章节信息
        insertClassifications(createReqVO.getClassifications(), id, getTenantId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createQuestionBatch(CmsQuestionSaveReqVO createReqVO) throws IllegalAccessException {
        // 插入
        long parentId = new hyId_().getId();
        List<CmsQuestionSaveReqVO.SubQuestion> questionList = createReqVO.getQuestionList();
        for (CmsQuestionSaveReqVO.SubQuestion question : questionList) {
            CmsContentDO content = buildContent(createReqVO, question);
            content.setId(null);
            content.setParentId(parentId);
            Long id = insertContent(content, createReqVO.getTableName());
            // 关联栏目和章节信息
            insertClassifications(createReqVO.getClassifications(), id, getTenantId());
        }
    }

    /**
     * 填充公共字段
     */
    private void populateCommonFields(CmsContentDO content, List<CmsClassificationsReqVO> classifications) {
        content.setSubjected(hasSubject(classifications) ? 1 : 0);
        content.setCreator(getUserId());
        content.setUpdater(getUserId());
        content.setTenantId(getTenantId());
    }

    @Override
    public Long insertContent(CmsContentDO content, String tableName) throws IllegalAccessException {
        return cmsContentMapper.insertContent(content, tableName, jdbcTemplate);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateQuestion(CmsQuestionSaveReqVO updateReqVO) throws IllegalAccessException {
        // 校验存在
        CmsContentDO contentDO = cmsContentMapper.getContentDetail(updateReqVO.getId(), updateReqVO.getTableName());
        if (contentDO == null) {
            throw exception(CONTENT_NOT_EXISTS);
        }
        List<Long> ids = new ArrayList<>();
        if (contentDO.getParentId() > 0) {
            ids = cmsContentMapper.selectListByParentId(contentDO.getParentId())
                    .stream()
                    .map(CmsExamContentRespVO::getId)
                    .toList();
        }

        if (isCompositeToComposite(contentDO, updateReqVO)) {
            handleCompositeToComposite(updateReqVO);
        } else if (isCompositeToNonComposite(contentDO, updateReqVO)) {
            handleCompositeToNonComposite(updateReqVO, ids);
        } else if (isNonCompositeToComposite(contentDO, updateReqVO)) {
            handleNonCompositeToComposite(updateReqVO);
        } else {
            handleNonCompositeToNonComposite(updateReqVO);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateQuestionDuplication(CmsQuestionSaveReqVO updateReqVO) throws IllegalAccessException {
        // 1. 更新数据
        updateQuestion(updateReqVO);
        // 2. 删除其他数据
        CmsContentDeleteReqVO deleteReqVO = new CmsContentDeleteReqVO()
                .setIds(updateReqVO.getIds())
                .setSiteId(updateReqVO.getSiteId())
                .setTableName(updateReqVO.getTableName());
        deleteContent(deleteReqVO);
    }

    @Override
    public void updateDuplicationStatus(List<Long> ids) {
        cmsContentMapper.updateDuplicationStatus(ids, 1);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchCheckQuestion(CmsQuestionSaveReqVO reqVO) {
        // 1. 创建线程池，线程数可根据实际情况调整
        ExecutorService executor = Executors.newFixedThreadPool(10);
        try {
            // 2.先处理复合题：先查询所有带 parentId 的数据，再按 parentId 分组
            List<CmsExamQuestionUncheckedDO> listWithParentId = examQuestionUncheckedMapper.selectListWithParentId();
            Map<Long, List<CmsExamQuestionUncheckedDO>> groupedList = listWithParentId.stream()
                    .collect(Collectors.groupingBy(CmsExamQuestionUncheckedDO::getParentId));

            hyId_ snowflake = new hyId_();

            // 将复合题处理任务组装为 Callable 任务列表
            List<Callable<Void>> compoundTasks = new ArrayList<>();
            groupedList.forEach((parentId, groupList) -> {
                if (groupList.size() > 1) { // 只有同一 parentId 下存在多条记录时，才视为复合题
                    Long pid = snowflake.getId();
                    for (CmsExamQuestionUncheckedDO uncheckedDO : groupList) {
                        compoundTasks.add(() -> {
                            processUncheckedDO(reqVO, uncheckedDO, pid);
                            return null;
                        });
                    }
                }
            });
            // 并发执行所有复合题任务
            List<Future<Void>> compoundFutures = null;
            try {
                compoundFutures = executor.invokeAll(compoundTasks);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            // 等待所有复合题任务执行完成
            for (Future<Void> future : compoundFutures) {
                try {
                    future.get();
                } catch (InterruptedException | ExecutionException e) {
                    throw new RuntimeException("处理复合题时出错", e);
                }
            }
            // 3. 分页处理剩余题目
            Long lastId = 0L;
            while (true) {
                List<CmsExamQuestionUncheckedDO> list = examQuestionUncheckedMapper.selectListAfterId(lastId, 300, 0L);
                // 如果当前页没有数据，则退出循环
                if (list == null || list.isEmpty()) {
                    break;
                }
                // 将当前页数据封装为 Callable 任务
                List<Callable<Void>> tasks = list.stream()
                        .map(uncheckedDO -> (Callable<Void>) () -> {
                            processUncheckedDO(reqVO, uncheckedDO, 0L);
                            return null;
                        })
                        .collect(Collectors.toList());

                // 并发执行当前页所有任务，并等待完成
                List<Future<Void>> futures = null;
                try {
                    futures = executor.invokeAll(tasks);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                // 4. 等待当前页的所有任务执行完成
                for (Future<?> future : futures) {
                    try {
                        future.get();
                    } catch (InterruptedException | ExecutionException e) {
                        // 可以在这里对异常进行记录或其他处理
                        throw new RuntimeException(e);
                    }
                }
                // 处理下一页数据
                lastId = list.get(list.size() - 1).getId();
            }
        } finally {
            // 5. 关闭线程池，释放资源
            executor.shutdown(); // 关闭线程池
            try {
                if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * 处理单条审核数据的通用逻辑：转换、创建题目、归档及删除原记录
     *
     * @param reqVO      业务请求参数
     * @param uncheckedDO  待处理的审核数据
     * @param pid        复合题统一父ID；非复合题传 0L
     */
    @Transactional(rollbackFor = Exception.class)
    protected void processUncheckedDO(CmsQuestionSaveReqVO reqVO, CmsExamQuestionUncheckedDO uncheckedDO, Long pid) {
        try {
            // 将审核数据转换为保存数据，并传入对应的父ID（复合题时使用非 0 的 pid）
            CmsQuestionSaveReqVO saveVO = getSaveReqVO(reqVO, uncheckedDO, pid);
            createQuestion(saveVO);
            // 归档审核数据：标记已审核、更新数据库状态、归档记录、删除原记录
            uncheckedDO.setIsChecked(true);
            examQuestionUncheckedMapper.updateById(uncheckedDO);
            examQuestionUncheckedMapper.archive(uncheckedDO.getId(), reqVO.getTableName());
            examQuestionUncheckedMapper.deleteCompletelyById(uncheckedDO.getId());
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    private static CmsQuestionSaveReqVO getSaveReqVO(CmsQuestionSaveReqVO reqVO, CmsExamQuestionUncheckedDO uncheckedDO, Long parentId) {
        return new CmsQuestionSaveReqVO()
                .setSiteId(reqVO.getSiteId())
                .setTableName(reqVO.getTableName())
                .setQuestionType(reqVO.getQuestionType())
                .setClassifications(reqVO.getClassifications())
                .setContent(uncheckedDO.getContent())
                .setOptionBox(uncheckedDO.getOptionBox())
                .setAnswer(uncheckedDO.getAnswer())
                .setAnalysis(uncheckedDO.getAnswerAnaly())
                .setPoint(uncheckedDO.getAnswerPoint())
                .setParentId(parentId)
                .setParentQuestion(uncheckedDO.getParentQuestion())
                .setParentSonOrder(uncheckedDO.getParentSonOrder())
                .setDifficulty(uncheckedDO.getDifficulty())
                .setQuestionYear(uncheckedDO.getQuestionYear())
                .setPattern(getCodeByPatternName(uncheckedDO.getType()))
                .setParentSonPattern(getCodeByPatternName(uncheckedDO.getParentSonPattern()));
    }


    private boolean isCompositeToComposite(CmsContentDO contentDO, CmsQuestionSaveReqVO updateReqVO) {
        return contentDO.getPattern() == 8 && updateReqVO.getPattern() == 8;
    }

    private boolean isCompositeToNonComposite(CmsContentDO contentDO, CmsQuestionSaveReqVO updateReqVO) {
        return contentDO.getPattern() == 8 && updateReqVO.getPattern() != 8;
    }

    private boolean isNonCompositeToComposite(CmsContentDO contentDO, CmsQuestionSaveReqVO updateReqVO) {
        return contentDO.getPattern() != 8 && updateReqVO.getPattern() == 8;
    }

    private void handleCompositeToComposite(CmsQuestionSaveReqVO updateReqVO) throws IllegalAccessException {
        List<CmsQuestionSaveReqVO.SubQuestion> list = updateReqVO.getQuestionList();
        for (CmsQuestionSaveReqVO.SubQuestion question : list) {
            CmsContentDO content = buildContent(updateReqVO, question);
            cmsContentMapper.updateContent(content, updateReqVO.getTableName(), jdbcTemplate);
            updateClassifications(updateReqVO);
        }
    }

    private void handleCompositeToNonComposite(CmsQuestionSaveReqVO updateReqVO, List<Long> ids) throws IllegalAccessException {
        deleteRemainingSubQuestions(updateReqVO, ids);
        CmsContentDO updateObj = BeanUtils.toBean(updateReqVO, CmsContentDO.class);
        String text = updateReqVO.getContent() + " " + updateReqVO.getOptionBox();
        updateObj.setFingerprint(getFingerprint(text));
        updateObj.setUpdater(getUserId());
        cmsContentMapper.updateContent(updateObj, updateReqVO.getTableName(), jdbcTemplate);
        updateClassifications(updateReqVO);
    }

    private void handleNonCompositeToComposite(CmsQuestionSaveReqVO updateReqVO) throws IllegalAccessException {
        long parentId = new hyId_().getId();
        List<CmsQuestionSaveReqVO.SubQuestion> updateList = updateReqVO.getQuestionList();
        for (CmsQuestionSaveReqVO.SubQuestion question : updateList) {
            CmsContentDO content = buildContent(updateReqVO, question);
            content.setParentId(parentId);

            if (question.getId() != null && question.getId().equals(updateReqVO.getId())) {
                cmsContentMapper.updateContent(content, updateReqVO.getTableName(), jdbcTemplate);
                updateClassifications(updateReqVO);
            } else {
                Long id = insertContent(content, updateReqVO.getTableName());
                insertClassifications(updateReqVO.getClassifications(), id, getTenantId());
            }
        }
    }

    private void handleNonCompositeToNonComposite(CmsQuestionSaveReqVO updateReqVO) throws IllegalAccessException {
        CmsContentDO updateObj = BeanUtils.toBean(updateReqVO, CmsContentDO.class);
        String text = updateReqVO.getContent() + " " + updateReqVO.getOptionBox();
        updateObj.setFingerprint(getFingerprint(text));
        updateObj.setUpdater(getUserId());
        cmsContentMapper.updateContent(updateObj, updateReqVO.getTableName(), jdbcTemplate);
        updateClassifications(updateReqVO);
    }

    private CmsContentDO buildContent(CmsQuestionSaveReqVO reqVO, CmsQuestionSaveReqVO.SubQuestion question) throws IllegalAccessException {
        CmsContentDO content = BeanUtils.toBean(question, CmsContentDO.class);
        content.setSiteId(reqVO.getSiteId());
        content.setPattern(reqVO.getPattern());
        content.setQuestionType(reqVO.getQuestionType());
        content.setParentQuestion(reqVO.getParentQuestion());
        content.setDifficulty(reqVO.getDifficulty());
        content.setQuestionYear(reqVO.getQuestionYear());
        populateCommonFields(content, reqVO.getClassifications());
        String text = reqVO.getContent() + " " + reqVO.getOptionBox();
        content.setFingerprint(getFingerprint(text));
        return content;
    }

    private long getFingerprint(String text) {
        // 清洗文本，只保留字母、数字和中文字符, 避免了正则表达式的开销，适合处理大量数据
        StringBuilder cleanedText = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (Character.isLetterOrDigit(c) || Character.toString(c).matches("[\\u4e00-\\u9fa5]")) {
                cleanedText.append(c);
            }
        }
        text = cleanedText.toString();
        return SimHashUtil.computeSimHash(text);
    }


    private void deleteRemainingSubQuestions(CmsQuestionSaveReqVO updateReqVO, List<Long> ids) {
        List<Long> delIds = new ArrayList<>();
        for (Long id : ids) {
            if (!Objects.equals(id, updateReqVO.getId())) {
                delIds.add(id);
            }
        }
        deleteContent(new CmsContentDeleteReqVO()
                .setIds(delIds)
                .setTableName(updateReqVO.getTableName())
                .setSiteId(updateReqVO.getSiteId()));
    }

    private void updateClassifications(CmsQuestionSaveReqVO updateReqVO) {
        //清空原有标签
        cmsQuestionAssignMapper.delete(CmsQuestionAssignDO::getInfoId, updateReqVO.getId());
        //更新标签
        insertClassifications(updateReqVO.getClassifications(), updateReqVO.getId(), getTenantId());
    }


    @Override
    public void deleteContent(CmsContentDeleteReqVO deleteReqVO) {
        for (Long id : deleteReqVO.getIds()) {
            // 校验存在
            validateInfoNewsSoftPublishExists(id, deleteReqVO.getTableName());
            // 删除
            Long userId = WebFrameworkUtils.getLoginUserId();
            cmsContentMapper.deleteContent(id, deleteReqVO.getTableName(), userId);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRecycleContent(CmsContentDeleteReqVO deleteReqVO) {
        for (Long id : deleteReqVO.getIds()) {
            // 校验存在
            validateInfoNewsSoftPublishExists(id, deleteReqVO.getTableName());
            // 删除
            cmsContentMapper.deleteRecycleContent(id, deleteReqVO.getTableName());
            //清空相关标签
            cmsQuestionAssignMapper.delete(CmsQuestionAssignDO::getInfoId, id);
        }
    }

    private void validateInfoNewsSoftPublishExists(Long id, String tableName) {
        if (cmsContentMapper.getContentDetail(id, tableName) == null) {
            throw exception(CONTENT_NOT_EXISTS);
        }
    }

    @Override
    public CmsContentDO getContentDetail(Long id, String tableName) {
        return cmsContentMapper.getContentDetail(id, tableName);
    }

    @Override
    public PageResult<CmsContentDO> getContentPage(CmsContentPageReqVO pageReqVO) {
        String tableName = "cms_info_" + pageReqVO.getTableName();
        Integer offset = (pageReqVO.getPageNo() - 1) * pageReqVO.getPageSize();
        List<CmsContentDO> records = cmsContentMapper.selectByCateId(pageReqVO, tableName, offset);
        long total = cmsContentMapper.selectTotalCountByCateId(pageReqVO, tableName);
        return new PageResult<>(records, total);
    }




    @Override
    public PageResult<CmsContentDO> getRecycleContent(CmsContentPageReqVO pageReqVO) {
        String tableName = "cms_info_" + pageReqVO.getTableName();
        Integer offset = (pageReqVO.getPageNo() - 1) * pageReqVO.getPageSize();
        List<CmsContentDO> records = cmsContentMapper.selectRecycleContent(pageReqVO, tableName, offset);
        long total = cmsContentMapper.selectTotalCountRecycle(pageReqVO, tableName);
        return new PageResult<>(records, total);
        //return cmsContentMapper.selectRecycleContent(pageReqVO);
    }

    @Override
    public void restoreContent(CmsContentDeleteReqVO updateReqVO) {
        for (Long id : updateReqVO.getIds()) {
            // 校验存在
            validateInfoNewsSoftPublishExists(id, updateReqVO.getTableName());
            // 还原
            Long userId = WebFrameworkUtils.getLoginUserId();
            cmsContentMapper.restoreContent(id, updateReqVO.getTableName(), userId);
        }
    }


    @Override
    public List<CmsClassificationsRespVO> getClassifications(Long id, String tName, Long siteId) {
        String tableName = "cms_info_" + tName;
        List<CmsClassificationsReqVO> classificationsVO = cmsContentMapper.getClassifications(id, tableName);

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
    public void insertClassifications(List<CmsClassificationsReqVO> classifications, Long id, Long tenantId) {
        //空列表检查
        if (CollectionUtils.isEmpty(classifications)) {
            return;
        }

        Set<CmsQuestionAssignDO> assignList = new HashSet<>();
        //检查科目是否为公共科目
        for (CmsClassificationsReqVO vo : classifications) {
            //如果SubjectId不为空则检查是否为公共科目
            if (vo.getSubjectId() != null && vo.getSubjectId() != 0) {
                List<CmsSubjectTreeVO> categories = cmsSubjectService.selectAssociatedCate(vo.getSubjectId());
                if (!CollectionUtils.isEmpty(categories)) {
                    for (CmsSubjectTreeVO item : categories) {
                        CmsQuestionAssignDO assignDO = createAssignDO(vo, id, tenantId);
                        assignDO.setCategoryId(Long.valueOf(item.getId()));
                        assignDO.setCategoryName(item.getName());
                        assignList.add(assignDO);
                    }
                }
            } else {
                CmsQuestionAssignDO assignDO = createAssignDO(vo, id, tenantId);
                assignList.add(assignDO);
            }
        }
        //批量插入
        cmsQuestionAssignMapper.insertBatch(assignList);
    }

    private CmsQuestionAssignDO createAssignDO(CmsClassificationsReqVO vo, Long infoId, Long tenantId) {
        CmsQuestionAssignDO assignDO = BeanUtils.toBean(vo, CmsQuestionAssignDO.class);
        assignDO.setInfoId(infoId);
        assignDO.setTenantId(tenantId);
        return assignDO;
    }

    @Override
    public List<AppCmsQuestionRespVO> getPracticeQuestions(AppCmsQuestionReqVO reqVO) {
        return switch (reqVO.getStatus()) {
            case 11 -> cmsContentMapper.selectAnsweredQuestions(reqVO);
            case 12 -> cmsContentMapper.selectUnansweredQuestions(reqVO);
            case 13 -> cmsContentMapper.selectWrongAnsweredQuestions(reqVO);
            default -> cmsContentMapper.selectQuestions(reqVO);
        };
    }

    @Override
    public List<AppCmsQuestionRespVO> getWrongQuestionList(AppCmsQuestionReqVO reqVO) {
        return cmsContentMapper.selectWrongAnsweredQuestions(reqVO);
    }

    @Override
    public List<AppCmsQuestionRespVO> getDayQuestionList(AppCmsQuestionReqVO reqVO) {
        String key = RedisKeyConstants.EXERCISE_DAY + reqVO.getSubjectId().toString();
        // 尝试从缓存中获取数据
        List<String> cachedList = cmsCacheService.getList(key);
        // 如果缓存为空，从数据库中获取数据
        if (CollectionUtils.isEmpty(cachedList)) {
            List<AppCmsQuestionRespVO> respVO = cmsContentMapper.getDayQuestionList(reqVO);
            List<Object> objectList = respVO.stream()
                    .map(vo -> (Object) vo)
                    .collect(Collectors.toList());
            long expireTime = calculateExpireTimeAt4AM();
            cmsCacheService.setList(key, objectList, expireTime);
            // 直接返回从数据库获取的结果
            return respVO;
        }
        // 如果缓存不为空，将缓存数据反序列化并返回
        List<AppCmsQuestionRespVO> respVO = new ArrayList<>();
        cachedList.forEach(s -> {
            AppCmsQuestionRespVO vo = JSON.parseObject(s, AppCmsQuestionRespVO.class);
            respVO.add(vo);
        });
        return respVO;
    }

    @Override
    public List<Integer> getQuestionType(AppCmsQuestionReqVO reqVO) {
        return cmsContentMapper.selectListForType(reqVO);
    }

    @Override
    public CmsExamContentRespVO getQuestionBatch(CmsContentDO contentDO) {
        CmsExamContentRespVO respVO = BeanUtils.toBean(contentDO, CmsExamContentRespVO.class);
        List<CmsExamContentRespVO> questionList = cmsContentMapper.selectListByParentId(contentDO.getParentId());
        respVO.setQuestionList(questionList);
        return respVO;
    }


    private boolean hasSubject(List<CmsClassificationsReqVO> classifications) {
        return classifications.stream().anyMatch(vo -> vo.getSubjectId() != null && vo.getSubjectId() > 0);
    }

    private void addValueIfPositive(Long id, String prefix, String name, List<String> value) {
        if (id > 0) {
            value.add(prefix + ":" + id + ":" + name);
        }
    }

    private long calculateExpireTimeAt4AM() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime next4AM = now.plusDays(1).withHour(4).withMinute(0).withSecond(0).withNano(0);

        return Duration.between(now, next4AM).getSeconds();
    }


    @Override
    public List<CmsContentDO> selectQuestionsByPage(int offset, int pageSize) {
        return cmsContentMapper.selectQuestionsByPage(offset, pageSize);
    }

    @Override
    public void updateFingerprints(List<CmsContentDO> documents) {
        cmsContentMapper.updateFingerprints(documents);
    }

    @Override
    public void updateFingerprint(Long id, Long fingerprint) {
        cmsContentMapper.updateFingerprint(id, fingerprint);
    }

    @Override
    public List<CmsContentDO> getQuestionByIds(List<Long> ids, String tableName) {
        return cmsContentMapper.getContentDetailByIds(ids, tableName);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkTags() {

        //转换父级ID
        ExecutorService executor = Executors.newFixedThreadPool(10);
        try {
            // 2.先处理复合题：先查询所有带 parentId 的数据，再按 parentId 分组
            List<CmsContentDO> listWithParentId = cmsContentMapper.selectListWithParentId();
            Map<Long, List<CmsContentDO>> groupedList = listWithParentId.stream()
                    .collect(Collectors.groupingBy(CmsContentDO::getParentId));

            hyId_ snowflake = new hyId_();

            // 将复合题处理任务组装为 Callable 任务列表
            List<Callable<Void>> compoundTasks = new ArrayList<>();
            groupedList.forEach((parentId, groupList) -> {
                if (groupList.size() > 1) { // 只有同一 parentId 下存在多条记录时，才视为复合题
                    Long pid = snowflake.getId();
                    for (CmsContentDO uncheckedDO : groupList) {
                        compoundTasks.add(() -> {
                            // 更新复合题的 pid
                            cmsContentMapper.updateParentId(uncheckedDO.getId(),pid);
                            log.info("处理复合题：{} -> {} -> {}", parentId, uncheckedDO.getId(), pid);
                            return null;
                        });
                    }
                }
            });
            // 并发执行所有复合题任务
            List<Future<Void>> compoundFutures = null;
            try {
                compoundFutures = executor.invokeAll(compoundTasks);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            // 等待所有复合题任务执行完成
            for (Future<Void> future : compoundFutures) {
                try {
                    future.get();
                } catch (InterruptedException | ExecutionException e) {
                    throw new RuntimeException("处理复合题时出错", e);
                }
            }
        }finally {
            // 5. 关闭线程池，释放资源
            executor.shutdown(); // 关闭线程池
            try {
                if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }

        //// ================== 更新分配表中的科目章节小节名 ===============
        //List<CmsQuestionAssignDO> list = cmsQuestionAssignMapper.selectList();
        //System.out.println("总计数量: " + list.size());
        //// 提取 Set<Long> subjectIds
        //Set<Long> subjectIds = list.stream()
        //        .map(CmsQuestionAssignDO::getSubjectId)
        //        .filter(Objects::nonNull)
        //        .collect(Collectors.toSet());
        //
        //// 提取 Set<Long> chapterIds
        //Set<Long> chapterIds = list.stream()
        //        .map(CmsQuestionAssignDO::getChapterId)
        //        .filter(Objects::nonNull)
        //        .collect(Collectors.toSet());
        //
        //// 提取 Set<Long> sectionIds
        //Set<Long> sectionIds = list.stream()
        //        .map(CmsQuestionAssignDO::getSectionId)
        //        .filter(Objects::nonNull)
        //        .collect(Collectors.toSet());
        //
        //
        //long n0 = subjectIds.size();
        //long n1 = chapterIds.size();
        //long n2 = sectionIds.size();
        //System.out.println("subjectIds: " + n0);
        //System.out.println("chapterIds: " + n1);
        //System.out.println("sectionIds: " + n2);
        //
        //
        ////遍历更新
        //for (Long id : subjectIds) {
        //    CmsSubjectDO subject = cmsSubjectService.getSubjects(id);
        //    if (subject != null) {
        //            LambdaUpdateWrapper<CmsQuestionAssignDO> updateWrapper = new LambdaUpdateWrapper<>();
        //            updateWrapper.eq(CmsQuestionAssignDO::getSubjectId, id)
        //                    .set(CmsQuestionAssignDO::getSubjectName, subject.getName());
        //            cmsQuestionAssignMapper.update(null, updateWrapper);
        //    }
        //}
        //
        //System.out.println("科目更新完毕");
        //
        //for (Long id : chapterIds) {
        //    CmsChapterDO chapter = cmsChapterMapper.selectById(id);
        //    if (chapter != null) {
        //        LambdaUpdateWrapper<CmsQuestionAssignDO> updateWrapper = new LambdaUpdateWrapper<>();
        //        updateWrapper.eq(CmsQuestionAssignDO::getChapterId, id)
        //                .set(CmsQuestionAssignDO::getChapterName, chapter.getName());
        //        cmsQuestionAssignMapper.update(null, updateWrapper);
        //    }
        //}
        //
        //System.out.println("章节更新完毕");
        //
        //for (Long id : sectionIds) {
        //    CmsSectionDO section = cmsSectionMapper.selectById(id);
        //    if (section != null) {
        //        LambdaUpdateWrapper<CmsQuestionAssignDO> updateWrapper = new LambdaUpdateWrapper<>();
        //        updateWrapper.eq(CmsQuestionAssignDO::getSectionId, id)
        //                .set(CmsQuestionAssignDO::getSectionName, section.getName());
        //        cmsQuestionAssignMapper.update(null, updateWrapper);
        //    }
        //}
        //
        //System.out.println("小节更新完毕");


        // ==================  检查分配表中的科目章节小节是否有不存在而未删除的情况 ===============
        //Set<Long> idsSection = cmsContentMapper.getSectionIds();
        //long n0 = idsSection.size();
        //System.out.println("总小节数量：" + n0);
        //List<Long> missingSection = new ArrayList<>();
        //
        //// 遍历 1 到 1700，查找缺失的数值
        //for (long i = 1; i <= 4960; i++) {
        //    if (!idsSection.contains(i)) {
        //        missingSection.add(i);
        //    }
        //}
        //String result0 = missingSection.stream()
        //        .map(String::valueOf)                // 将 Long 转换为 String
        //        .collect(Collectors.joining(","));
        //System.out.println("缺失的小节数量：" + missingSection.size());
        //System.out.println("缺失的小节：" + result0);
        //
        ////    查询
        //List<CmsQuestionAssignDO> infoByIdsSection = cmsQuestionAssignMapper.getInfoByIds(null, null, missingSection, null);
        //System.out.println("缺失小节的文档数量：" + infoByIdsSection.size());
        //
        //
        //for (CmsQuestionAssignDO info : infoByIdsSection) {
        //    LambdaUpdateWrapper<CmsQuestionAssignDO> updateWrapper = new LambdaUpdateWrapper<>();
        //    updateWrapper.eq(CmsQuestionAssignDO::getInfoId, info.getInfoId())
        //            .set(CmsQuestionAssignDO::getSectionId, 0L)
        //            .set(CmsQuestionAssignDO::getSectionName, "");
        //    cmsQuestionAssignMapper.update(null, updateWrapper);
        //}

        //Set<Long> idsChapter = cmsContentMapper.getChapterIds();
        //long n1 = idsChapter.size();
        //System.out.println("总章节数量：" + n1);
        //List<Long> missingChapter = new ArrayList<>();
        //
        //// 遍历 1 到 1700，查找缺失的数值
        //for (long i = 1; i <= 1670; i++) {
        //    if (!idsChapter.contains(i)) {
        //        missingChapter.add(i);
        //    }
        //}
        //String result = missingChapter.stream()
        //        .map(String::valueOf)                // 将 Long 转换为 String
        //        .collect(Collectors.joining(","));
        //System.out.println("缺失的章节数量：" + missingChapter.size());
        //System.out.println("缺失的章节：" + result);
        //
        ////    查询
        //List<CmsQuestionAssignDO> infoByIdsChapter = cmsQuestionAssignMapper.getInfoByIds(null, missingChapter, null, null);
        //System.out.println("缺失章节的文档数量：" + infoByIdsChapter.size());

        //for (CmsQuestionAssignDO info : infoByIdsChapter) {
        //    LambdaUpdateWrapper<CmsQuestionAssignDO> updateWrapper = new LambdaUpdateWrapper<>();
        //    updateWrapper.eq(CmsQuestionAssignDO::getInfoId, info.getInfoId())
        //            .set(CmsQuestionAssignDO::getChapterId, 0L)
        //            .set(CmsQuestionAssignDO::getChapterName, "")
        //            .set(CmsQuestionAssignDO::getSectionId, 0L)
        //            .set(CmsQuestionAssignDO::getSectionName, "");
        //    cmsQuestionAssignMapper.update(null, updateWrapper);
        //}


        //Set<Long> idsSubject = cmsContentMapper.getSubjectIds();
        //long n2 = idsSubject.size();
        //System.out.println("总科目数量：" + n2);
        //List<Long> missingSubject = new ArrayList<>();
        //
        //// 遍历 1 到 1700，查找缺失的数值
        //for (long i = 1; i <= 400; i++) {
        //    if (!idsSubject.contains(i)) {
        //        missingSubject.add(i);
        //    }
        //}
        //String result2 = missingSubject.stream()
        //        .map(String::valueOf)                // 将 Long 转换为 String
        //        .collect(Collectors.joining(","));
        //System.out.println("缺失的科目数量：" + missingSubject.size());
        //System.out.println("缺失的科目：" + result2);
        //
        ////    查询
        //List<CmsQuestionAssignDO> infoByIdsSubject = cmsQuestionAssignMapper.getInfoByIds(missingSubject, null, null, null);
        //System.out.println("缺失科目的文档数量：" + infoByIdsSubject.size());
        //System.out.println("缺失科目的文档最小ID：" + infoByIdsSubject.get(0).getInfoId());
        //System.out.println("缺失科目的文档最大ID：" + infoByIdsSubject.getLast().getInfoId());

        //List<Long> infoIds = new ArrayList<>();
        //for (CmsQuestionAssignDO info : infoByIdsSubject) {
        //    LambdaUpdateWrapper<CmsQuestionAssignDO> updateWrapper = new LambdaUpdateWrapper<>();
        //    updateWrapper.eq(CmsQuestionAssignDO::getInfoId, info.getInfoId())
        //            .set(CmsQuestionAssignDO::getSubjectId, 0L)
        //            .set(CmsQuestionAssignDO::getSubjectName, "")
        //            .set(CmsQuestionAssignDO::getChapterId, 0L)
        //            .set(CmsQuestionAssignDO::getChapterName, "")
        //            .set(CmsQuestionAssignDO::getSectionId, 0L)
        //            .set(CmsQuestionAssignDO::getSectionName, "");
        //    cmsQuestionAssignMapper.update(null, updateWrapper);
        //    infoIds.add(info.getInfoId());
        //}
        //cmsContentMapper.updateSubjectedStatus(infoIds, 0);

        //Set<Long> idsInfo = cmsContentMapper.getInfoIds();
        //long n3 = idsInfo.size();
        //System.out.println("总信息数量：" + n3);
        //List<Long> missingInfo = new ArrayList<>();
        //
        //for (long i = 1; i <= 190000; i++) {
        //    if (!idsInfo.contains(i)) {
        //        missingInfo.add(i);
        //    }
        //}
        //String result3 = missingSubject.stream()
        //        .map(String::valueOf)                // 将 Long 转换为 String
        //        .collect(Collectors.joining(","));
        //System.out.println("缺失的信息数量：" + missingInfo.size());
        //System.out.println("缺失的信息ID：" + result3);
        //
        //List<CmsQuestionAssignDO> infoByIdsInfo= cmsQuestionAssignMapper.getInfoByIds(null,null,null, missingInfo);
        //System.out.println("缺失信息的文档数量：" + infoByIdsInfo.size());
        // //删除信息
        //for (CmsQuestionAssignDO infoB : infoByIdsInfo ){
        //    cmsQuestionAssignMapper.delete(CmsQuestionAssignDO::getInfoId, infoB.getInfoId());
        //}
        //
        //List<CmsQuestionAssignDO> infoByIdsInfo2= cmsQuestionAssignMapper.getInfoByIds(null,null,null, missingInfo);
        //System.out.println("重新查询缺失信息的文档数量：" + infoByIdsInfo2.size());


    }


}