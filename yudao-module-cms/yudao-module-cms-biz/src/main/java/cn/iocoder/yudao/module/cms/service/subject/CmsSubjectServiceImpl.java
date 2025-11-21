package cn.iocoder.yudao.module.cms.service.subject;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.controller.admin.chapter.vo.CmsChapterNodeVO;
import cn.iocoder.yudao.module.cms.controller.admin.chapter.vo.CmsChapterSaveReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.section.vo.CmsSectionRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.*;
import cn.iocoder.yudao.module.cms.controller.app.chapter.vo.AppCmsChapterRespVO;
import cn.iocoder.yudao.module.cms.controller.app.content.qBank.vo.CmsQuestionAIReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.chapter.CmsChapterDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentAssignDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.section.CmsSectionDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.subject.CmsSubjectDO;
import cn.iocoder.yudao.module.cms.dal.mysql.column.CmsColumnMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentAssignMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.subject.CmsSubjectMapper;
import cn.iocoder.yudao.module.cms.service.chapter.CmsChapterService;
import cn.iocoder.yudao.module.cms.service.column.impl.CatalogType_Common;
import cn.iocoder.yudao.module.cms.service.section.CmsSectionService;
import cn.iocoder.yudao.module.cms.utils.CmsCommonUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 科目 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
@Slf4j
@RequiredArgsConstructor
public class CmsSubjectServiceImpl implements CmsSubjectService {

    private final CmsColumnMapper columnMapper;

    private final CmsSubjectMapper cmsSubjectMapper;

    private final CmsChapterService cmsChapterService;

    private final CmsSectionService cmsSectionService;

    private final CmsContentAssignMapper cmsContentAssignMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean createWithChapters(CmsSubjectWithChapterVO createReqVO) {
        // 1. 关联已有科目
        if (createReqVO.getAssociated()) {
            handleAssociatedSubjects(createReqVO.getSubjectIds(), createReqVO.getCategoryId());
            return true;
        }
        // 2. 新增科目
        validateSubjectNameExists(createReqVO.getName(), createReqVO.getSiteId());
        CmsSubjectDO subjectDO = BeanUtils.toBean(createReqVO, CmsSubjectDO.class);
        subjectDO.setId(IdUtils.getSnowflakeId());
        cmsSubjectMapper.insert(subjectDO);
        // 3. 批量新增章节和小节
        List<CmsChapterSaveReqVO> chapters = createReqVO.getChapters();
        if (CollUtil.isNotEmpty(chapters)) {
            chapters.forEach(chapter -> chapter.setSubjectId(subjectDO.getId()));
            cmsChapterService.createChapterBatch(createReqVO.getChapters());
        }
        return true;
    }

    @Override
    public void updateSubjectCategoryIds(Long categoryId) {
        List<CmsSubjectDO> list = getSubjectsByCateId(categoryId);
        if (CollUtil.isEmpty(list)) {
            return;
        }
        for (CmsSubjectDO subject : list){
            List<Long> ids = subject.getCategoryIds();
            if (ids != null) {
                ids.remove(categoryId);
                subject.setCategoryIds(ids);
            }
        }
        cmsSubjectMapper.updateBatch(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSubjects(CmsSubjectWithChapterVO updateReqVO) {
        // 校验存在
        CmsSubjectDO subject = getSubjects(updateReqVO.getId());
        // 更新
        CmsSubjectDO updateObj = BeanUtils.toBean(updateReqVO, CmsSubjectDO.class);
        try {
            cmsSubjectMapper.updateById(updateObj);
        } catch (Exception e) {
            log.error("科目名重复: {}", e.getMessage(), e);
            throw exception(CMS_SUBJECT_NAME_EXISTS);
        }

        // 获取关联的类别ID
        List<Long> older = subject.getCategoryIds();
        List<Long> newer = updateReqVO.getCategoryIds();
        // 计算类别ID的差异
        List<Set<Long>> categoryIds = CmsCommonUtils.compareSets(older, newer);

        // 批量删除旧的关联关系和信息分配
        if (CollUtil.isNotEmpty(categoryIds.get(0))) {
            deleteOldAssociations(updateObj.getId(), categoryIds.get(0));
        }

        // 处理信息分配
        if (!updateReqVO.getName().equals(subject.getName())) {
            cmsContentAssignMapper.updateSubjectName(updateObj.getId(), updateObj.getName());
        }

        // 处理信息分配
        if (CollUtil.isNotEmpty(categoryIds.get(2))) {
            handleQuestionAssigns(categoryIds.get(2), updateObj.getId(), categoryIds.get(1));
        }
    }

    // 处理信息分配
    private void handleQuestionAssigns(Set<Long> commonCategoryIds, Long subjectId, Set<Long> categoryIds) {
        Long cateId = commonCategoryIds.stream().findFirst().orElse(null);
        if (cateId == null || CollUtil.isEmpty(categoryIds)) {
            return;
        }

        List<CmsContentAssignDO> questionAssigns = cmsContentAssignMapper.selectList(
                new LambdaQueryWrapperX<CmsContentAssignDO>()
                        .eq(CmsContentAssignDO::getCategoryId, cateId)
                        .eq(CmsContentAssignDO::getSubjectId, subjectId));

        if (CollUtil.isEmpty(questionAssigns)) {
            return;
        }

        List<CmsColumnDO> columnList = columnMapper.selectList(CmsColumnDO::getId, categoryIds);
        if (CollUtil.isEmpty(columnList)) {
            return;
        }

        List<CmsContentAssignDO> toInsert = new ArrayList<>();
        for (CmsColumnDO column : columnList){
            for (CmsContentAssignDO original : questionAssigns){
                CmsContentAssignDO copy = new CmsContentAssignDO();
                BeanUtils.copyProperties(original, copy);
                copy.setCategoryId(column.getId());
                copy.setCategoryName(column.getName());
                toInsert.add(copy);
            }
        }
        // 批量插入
        if (CollUtil.isNotEmpty(toInsert)) {
            cmsContentAssignMapper.insertBatch(toInsert);
        }
    }

    // 批量删除旧的关联关系和信息分配
    private void deleteOldAssociations(Long subjectId, Set<Long> categoryIds) {
        for (Long categoryId : categoryIds) {
            cmsContentAssignMapper.deleteByCateIdAndSubjectId(categoryId, subjectId);
        }
    }


    @Override
    public void updateStatus(Long id, Integer isDefault) {
        // 校验存在
        validateTagsExists(id);
        CmsSubjectDO updateObj = new CmsSubjectDO()
                .setId(id)
                .setIsDefault(isDefault);
        cmsSubjectMapper.updateById(updateObj);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSubjects(Long id) {
        // 校验存在
        validateTagsExists(id);
        // 存在信息则不删除
        validateContentExists(id);
        // 校验是否有章节
        CmsChapterDO chapterDO = cmsChapterService.getChapterBySubjectId(id);
        if (chapterDO != null) {
            throw exception(CMS_SUBJECT_HAS_CHAPTER);
        }
        // 删除科目
        cmsSubjectMapper.deleteById(id);
    }
    private void validateTagsExists(Long id) {
        if (cmsSubjectMapper.selectById(id) == null) {
            throw exception(CMS_SUBJECT_NOT_EXISTS);
        }
    }
    private void validateContentExists(Long id) {
        List<CmsContentAssignDO> objects = cmsContentAssignMapper.selectList(CmsContentAssignDO::getSubjectId, id);
        if (CollUtil.isNotEmpty(objects)) {
            throw exception(CMS_SUBJECT_HAS_CONTENT);
        }
    }
    @Override
    public CmsSubjectDO getSubjects(Long id) {
        CmsSubjectDO subject = cmsSubjectMapper.selectById(id);
        if (subject == null) {
            throw exception(CMS_SUBJECT_NOT_EXISTS);
        }
        return subject;
    }
    @Override
    public List<CmsSubjectSimpleRespVO> getSubjectsList(Long siteId) {
        List<CmsSubjectDO> list = cmsSubjectMapper.selectList(CmsSubjectDO::getSiteId, siteId);
        return BeanUtils.toBean(list, CmsSubjectSimpleRespVO.class);

    }
    // 批量关联科目和栏目
    private void handleAssociatedSubjects(List<Long> subjectIds, Long categoryId) {
        if (CollUtil.isEmpty(subjectIds)) {
            throw exception(CMS_SUBJECT_ASSOCIATION_EMPTY);
        }
        CmsColumnDO column = columnMapper.selectById(categoryId);
        if (column == null) {
            throw exception(COLUMN_MANAGER_NOT_EXISTS);
        }

        List<CmsContentAssignDO> assignList  = cmsContentAssignMapper.selectList(
                new LambdaQueryWrapperX<CmsContentAssignDO>()
                        .eq(CmsContentAssignDO::getCategoryId, categoryId)
                        .in(CmsContentAssignDO::getSubjectId, subjectIds));

        for (CmsContentAssignDO vo : assignList ) {
            vo.setCategoryId(categoryId);
            vo.setCategoryName(column.getName());
        }
        cmsContentAssignMapper.insertBatch(assignList);
    }
    private void validateSubjectNameExists(String subjectName, Long siteId) {
        Long count = cmsSubjectMapper.selectCount(
                new LambdaQueryWrapperX<CmsSubjectDO>()
                        .eq(CmsSubjectDO::getSiteId, siteId)
                        .eq(CmsSubjectDO::getName, subjectName)
        );

        if (count > 0) {
            throw exception(CMS_SUBJECT_NAME_EXISTS);
        }
    }
    @Override
    public List<CmsSubjectRespVO> getSubjectListByCateId(CmsSubjectReqVO reqVO) {
        // 获取科目信息
        List<CmsSubjectDO> list = this.getSubjectsByCateId(reqVO.getCategoryId());
        List<CmsSubjectRespVO> respVO = BeanUtils.toBean(list, CmsSubjectRespVO.class);
        // 获取所有章节和小节信息，减少数据库查询次数
        List<CmsChapterDO> allChapters = cmsChapterService.getChapterList();
        List<CmsSectionDO> allSections = cmsSectionService.getSectionList();
        // 按科目分组的章节
        Map<Long, List<CmsChapterDO>> chaptersBySubject = allChapters.stream()
                .collect(Collectors.groupingBy(CmsChapterDO::getSubjectId));
        // 按章节分组的小节
        Map<Long, List<CmsSectionDO>> sectionsByChapter = allSections.stream()
                .collect(Collectors.groupingBy(CmsSectionDO::getChapterId));
        // 将章节信息转换为 VO
        Map<Long, List<CmsChapterNodeVO>> nodesByChapter = BeanUtils.toBean(chaptersBySubject, CmsChapterNodeVO.class);
        Map<Long, List<CmsSectionRespVO>> nodesBySection = BeanUtils.toBean(sectionsByChapter, CmsSectionRespVO.class);

        // 处理每个科目，设置章节和小节信息
        return respVO.stream()
                .map(subject -> {
                    // 获取章节信息
                    List<CmsChapterNodeVO> chapters = nodesByChapter.getOrDefault(subject.getId(), Collections.emptyList());
                    chapters.forEach(chapter -> {
                        // 获取小节信息
                        List<CmsSectionRespVO> sections = nodesBySection.getOrDefault(chapter.getId(), Collections.emptyList());
                        sections.forEach(section -> {
                            section.setChapterName(chapter.getName());
                        });
                        chapter.setSectionList(sections);
                        chapter.setSubjectName(subject.getName());
                    });
                    subject.setChapterList(chapters);
                    return subject;
                }).collect(Collectors.toList());
    }
    @Override
    public List<CmsSubjectDO> getSubjectsByCateId(Long categoryId) {
        List<CmsSubjectDO> list = cmsSubjectMapper.selectList(
                new LambdaQueryWrapperX<CmsSubjectDO>()
                        .like(CmsSubjectDO::getCategoryIds, categoryId.toString())
                        .orderByAsc(CmsSubjectDO::getMyOrder)
        );
        if(CollUtil.isEmpty(list)) return List.of();

        List<CmsSubjectDO> toList = new ArrayList<>();
        for (CmsSubjectDO subject : list) {
            List<Long> ids = subject.getCategoryIds();
            if (ids != null && ids.contains(categoryId)) {
                toList.add(subject);
            }
        }
        return toList;
    }

    public List<CmsSubjectDO> getSubjectsByCateIds(Set<Long> categoryIds) {
        if (CollUtil.isEmpty(categoryIds)) {
            return List.of();
        }
        List<CmsSubjectDO> allCandidates = cmsSubjectMapper.selectList(
                new LambdaQueryWrapperX<CmsSubjectDO>()
                        .and(wrapper -> {
                            for (Long categoryId : categoryIds) {
                                wrapper.or()
                                        .like(CmsSubjectDO::getCategoryIds, categoryId.toString());
                            }
                        })
                        .orderByAsc(CmsSubjectDO::getMyOrder)
        );

        // 第二步：Java 层精确过滤
        return allCandidates.stream()
                .filter(subject -> {
                    List<Long> ids = subject.getCategoryIds();
                    return ids != null && !Collections.disjoint(ids, categoryIds);
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<CmsSubjectTreeVO> getSubjectTree(Long categoryId) {
        // 获取科目信息
        List<CmsSubjectDO> list = this.getSubjectsByCateId(categoryId);
        List<CmsSubjectRespVO> subjects = BeanUtils.toBean(list, CmsSubjectRespVO.class);
        // 获取所有章节和小节信息，减少数据库查询次数
        Map<Long, List<CmsChapterDO>> chaptersBySubject = cmsChapterService.getChapterList().stream()
                .collect(Collectors.groupingBy(CmsChapterDO::getSubjectId));
        Map<Long, List<CmsSectionDO>> sectionsByChapter = cmsSectionService.getSectionList().stream()
                .collect(Collectors.groupingBy(CmsSectionDO::getChapterId));

        return subjects.stream()
                .map(subject -> createTreeNode("subject:", subject.getId(), subject.getName(),
                        chaptersBySubject.getOrDefault(subject.getId(), Collections.emptyList()).stream()
                                .map(chapter -> createTreeNode("chapter:", chapter.getId(), chapter.getName(),
                                        sectionsByChapter.getOrDefault(chapter.getId(), Collections.emptyList()).stream()
                                                .map(section -> createTreeNode("section:", section.getId(), section.getName(), null))
                                                .collect(Collectors.toList())))
                                .collect(Collectors.toList())))
                .collect(Collectors.toList());
    }

    @Override
    public Map<Long, List<CmsSubjectTreeVO>> getSubjectTreeMap(Set<Long> categoryIds) {
        // 查询所有 subject，并分组
        List<CmsSubjectDO> allSubjects = this.getSubjectsByCateIds(categoryIds);

        // 查询所有 chapter 和 section（只查一次）
        Map<Long, List<CmsChapterDO>> chaptersBySubject = cmsChapterService.getChapterList().stream()
                .collect(Collectors.groupingBy(CmsChapterDO::getSubjectId));
        Map<Long, List<CmsSectionDO>> sectionsByChapter = cmsSectionService.getSectionList().stream()
                .collect(Collectors.groupingBy(CmsSectionDO::getChapterId));

        // 构建结果树 Map<categoryId, List<SubjectTree>>
        Map<Long, List<CmsSubjectTreeVO>> result = new HashMap<>();

        for (CmsSubjectDO subject : allSubjects) {
            List<Long> cateIds = subject.getCategoryIds();
            if (cateIds == null) continue;

            CmsSubjectTreeVO subjectNode = createTreeNode("subject:", subject.getId(), subject.getName(),
                    chaptersBySubject.getOrDefault(subject.getId(), Collections.emptyList()).stream()
                            .map(chapter -> createTreeNode("chapter:", chapter.getId(), chapter.getName(),
                                    sectionsByChapter.getOrDefault(chapter.getId(), Collections.emptyList()).stream()
                                            .map(section -> createTreeNode("section:", section.getId(), section.getName(), null))
                                            .collect(Collectors.toList())))
                            .collect(Collectors.toList()));

            for (Long categoryId : cateIds) {
                if (!categoryIds.contains(categoryId)) continue; // 只处理目标集合内的栏目
                result.computeIfAbsent(categoryId, k -> new ArrayList<>()).add(subjectNode);
            }
        }
        return result;
    }

    private CmsSubjectTreeVO createTreeNode(String prefix, Long id, String name, List<CmsSubjectTreeVO> children) {
        return new CmsSubjectTreeVO()
                .setId(prefix + id + ":" + name)
                .setName(name)
                .setChildren(children);
    }

    //创建栏目和科目之间的关联
    @Override
    public void createColumnSubjectAss(List<Long> subjectIds, Long categoryId) {
        if (CollUtil.isEmpty(subjectIds) || categoryId == null) {
            return;
        }
        List<CmsSubjectDO> toUpdate = new ArrayList<>();
        List<CmsSubjectDO> subjectList = cmsSubjectMapper.selectList(CmsSubjectDO::getId, subjectIds);
        for (CmsSubjectDO subject : subjectList) {
            List<Long> categoryIds = subject.getCategoryIds();
            if (categoryIds == null) {
                categoryIds = new ArrayList<>();
            }
            if (categoryIds.contains(categoryId)) {
                continue;
            }
            categoryIds.add(categoryId);
            subject.setCategoryIds(categoryIds);
            toUpdate.add(subject);
        }
        if (CollUtil.isNotEmpty(toUpdate)) {
            cmsSubjectMapper.updateBatch(toUpdate);
        }
    }



    @Override
    @Transactional(rollbackFor = Exception.class)
    public void moveSubject(CmsSubjectMoveReqVO reqVO) {
        CmsSubjectDO subject = getSubjects(reqVO.getId());
        List<Long> categoryIds = subject.getCategoryIds();
        // 1. 校验目标栏目是否已绑定
        if (CollUtil.isNotEmpty(categoryIds) &&
                categoryIds.contains(reqVO.getCategoryId())) {
            throw exception(CMS_SUBJECT_CATE_EXISTS);
        }
        // 2. 校验目标栏目是否是通用栏目
        CmsColumnDO toCatalog = columnMapper.selectById(reqVO.getCategoryId());
        if (toCatalog == null) {
            throw exception(COLUMN_MANAGER_NOT_EXISTS);
        }
        if (!toCatalog.getCatalogType().equals(CatalogType_Common.ID)) {
            throw exception(CATALOG_MOVE_TO_NOT_COMMON);
        }
        CmsColumnDO sourceCatalog = columnMapper.selectById(reqVO.getFromCategoryId());
        if (sourceCatalog == null) {
            throw exception(COLUMN_MANAGER_NOT_EXISTS);
        }
        // 更新栏目信息
        categoryIds.remove(reqVO.getFromCategoryId());
        categoryIds.add(reqVO.getCategoryId());
        subject.setSiteId(toCatalog.getSiteId());
        subject.setCategoryIds(categoryIds);
        cmsSubjectMapper.updateById(subject);

        // 更新栏目和科目之间的关联
        List<CmsContentAssignDO> assignList  = cmsContentAssignMapper.selectList(
                new LambdaQueryWrapperX<CmsContentAssignDO>()
                        .eq(CmsContentAssignDO::getCategoryId, sourceCatalog.getId())
                        .eq(CmsContentAssignDO::getSubjectId, subject.getId()));

        for (CmsContentAssignDO assign : assignList){
            assign.setCategoryId(toCatalog.getId());

            try {
                cmsContentAssignMapper.updateById(assign);
            } catch (Exception e){
                log.error("[moveSubject][更新栏目和科目之间的关联异常] {}", e.getMessage());
            }
        }
    }

    @Override
    public List<Integer> getQuestionType(Long id) {
        return cmsContentAssignMapper.getQuestionType(id);
    }

    @Override
    public Map<String, List<CmsSubjectTreeVO>> getBelong(CmsQuestionAIReqVO reqVO) {
        if(reqVO == null ||
                ( reqVO.getChapterId() == null && reqVO.getSubjectId() == null && reqVO.getCategoryId() == null )
        ) {
            return null;
        }

        Map<String, List<CmsSubjectTreeVO>> result = new HashMap<>();
        if(IdUtils.validate(reqVO.getChapterId())) {
            List<CmsSectionDO> sections = cmsSectionService.getSectionListByChapterIds(List.of(reqVO.getChapterId()));
            List<CmsSubjectTreeVO> subjectTree = BeanUtils.toBean(sections, CmsSubjectTreeVO.class);
            result.put("小节列表", subjectTree);
        }else if(IdUtils.validate(reqVO.getSubjectId())) {
            List<AppCmsChapterRespVO> chapters = cmsChapterService.getChapterListBySubjectId(reqVO.getSubjectId());
            Set<Long> chapterIds = chapters.stream().map(AppCmsChapterRespVO::getId).collect(Collectors.toSet());
            Map<Long, List<CmsSectionDO>> sectionsByChapter = cmsSectionService.getSectionListByChapterIds(new ArrayList<>(chapterIds))
                    .stream().collect(Collectors.groupingBy(CmsSectionDO::getChapterId));
            List<CmsSubjectTreeVO> subjectTree = chapters.stream().map(chapter -> createTreeNode("chapter:", chapter.getId(), chapter.getName(),
                    sectionsByChapter.getOrDefault(chapter.getId(), Collections.emptyList()).stream()
                            .map(section -> createTreeNode("section:", section.getId(), section.getName(), null))
                            .collect(Collectors.toList())))
                    .toList();
            result.put("章节列表", subjectTree);
        }else if (IdUtils.validate(reqVO.getCategoryId())){
            List<CmsSubjectTreeVO> subjectTree = this.getSubjectTree(reqVO.getCategoryId());
            result.put("科目列表", subjectTree);
        }
        return result;
    }



}