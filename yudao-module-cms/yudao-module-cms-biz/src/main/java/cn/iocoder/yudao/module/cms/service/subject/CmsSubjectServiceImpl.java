package cn.iocoder.yudao.module.cms.service.subject;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.log.Log;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.cms.controller.admin.chapter.vo.CmsChapterNodeVO;
import cn.iocoder.yudao.module.cms.controller.admin.chapter.vo.CmsChapterSaveReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.section.vo.CmsSectionRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.section.vo.CmsSectionSaveReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.chapter.CmsChapterDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnSubjectDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsQuestionAssignDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.section.CmsSectionDO;
import cn.iocoder.yudao.module.cms.dal.mysql.column.CmsColumnSubjectMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsQuestionAssignMapper;
import cn.iocoder.yudao.module.cms.service.chapter.CmsChapterService;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.section.CmsSectionService;
import cn.iocoder.yudao.module.cms.utils.CmsCommonUtils;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.units.qual.C;
import org.checkerframework.checker.units.qual.N;
import org.dromara.hutool.core.stream.CollectorUtil;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.cms.dal.dataobject.subject.CmsSubjectDO;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.subject.CmsSubjectMapper;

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
public class CmsSubjectServiceImpl implements CmsSubjectService {

    @Resource
    @Lazy // 注入自己，所以延迟加载
    private CmsSubjectService self;
    @Resource
    private CmsSubjectMapper cmsSubjectMapper;

    @Resource
    private CmsColumnSubjectMapper cmsColumnSubjectMapper;

    @Resource
    private CmsChapterService cmsChapterService;
    @Resource
    private CmsSectionService cmsSectionService;

    @Resource
    private CmsContentMapper cmsContentMapper;

    @Resource
    private CmsQuestionAssignMapper cmsQuestionAssignMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createSubjects(CmsSubjectSaveReqVO createReqVO) {
        // 检查是否存在同名内容
        CmsSubjectDO existingSubject = cmsSubjectMapper.selectOne(
                CmsSubjectDO::getName, createReqVO.getName(),
                CmsSubjectDO::getSiteId, createReqVO.getSiteId());
        if (existingSubject == null) {
            return createNewSubject(createReqVO);
        } else {
            return self.handleExistingSubject(createReqVO, existingSubject);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean createWithChapters(CmsSubjectWithChapterVO createReqVO) {
        // 1. 关联已有科目
        if (createReqVO.getAssociated()) {
            handleAssociatedSubjects(createReqVO.getSubjectIds(), createReqVO.getCategoryId());
            return true;
        }

        // 将考试信息转换成JSON存储
        createReqVO.setProperties(JsonUtils.toJsonString(createReqVO.getInfo()));
        // 2. 新增科目
        CmsSubjectDO subjectDO = BeanUtils.toBean(createReqVO, CmsSubjectDO.class);
        Long subjectId = createSubject(subjectDO, createReqVO.getCategoryId());
        // 3. 创建科目与栏目的关联关系
        handleAssociatedCategory(subjectId, createReqVO.getAssociatedCateIds());
        // 4. 批量新增章节和小节
        List<CmsChapterSaveReqVO> chapters = createReqVO.getChapters();
        if (CollUtil.isNotEmpty(chapters)) {
            chapters.forEach(chapter -> chapter.setSubjectId(subjectId));
            cmsChapterService.createChapterBatch(createReqVO.getChapters());
        }
        return true;
    }

    @Override
    public List<CmsSubjectTreeVO> selectAssociatedCate(Long id) {
        return cmsSubjectMapper.selectAssociatedCate(id);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSubjects(CmsSubjectWithChapterVO updateReqVO) {
        // 校验存在
        validateTagsExists(updateReqVO.getId());
        // 将考试信息转换成JSON存储
        updateReqVO.setProperties(JsonUtils.toJsonString(updateReqVO.getInfo()));
        // 更新
        CmsSubjectDO updateObj = BeanUtils.toBean(updateReqVO, CmsSubjectDO.class);
        try {
            cmsSubjectMapper.updateById(updateObj);
        } catch (Exception e) {
            log.error("科目名重复: {}", e.getMessage(), e);
            throw exception(CMS_SUBJECT_NAME_EXISTS);
        }

        // 获取关联的类别ID
        List<Long> older = cmsSubjectMapper.selectAssociatedCate(updateObj.getId())
                .stream()
                .map(CmsSubjectTreeVO::getId)
                .map(Long::parseLong)
                .collect(Collectors.toList());
        List<Long> newer = updateReqVO.getAssociatedCateIds();
        // 计算类别ID的差异
        List<Set<Long>> categoryIds = CmsCommonUtils.compareSets(older, newer);

        // 批量删除旧的关联关系和信息分配
        if (CollUtil.isNotEmpty(categoryIds.get(0))) {
            deleteOldAssociations(updateObj.getId(), categoryIds.getFirst());
        }

        // 批量创建新的关联关系
        if (CollUtil.isNotEmpty(categoryIds.get(1))) {
            handleAssociatedCategory(updateObj.getId(), new ArrayList<>(categoryIds.get(1)));
        }

        // 处理信息分配
        if (CollUtil.isNotEmpty(categoryIds.get(2))) {
            handleQuestionAssigns(categoryIds.get(2), updateObj.getId(), categoryIds.get(1));
        }

        // 同步更新信息分配表中的章节名
        cmsContentMapper.updateSubjectName(updateObj.getId(), updateObj.getName());

    }

    // 处理信息分配
    private void handleQuestionAssigns(Set<Long> commonCategoryIds, Long subjectId, Set<Long> categoryIds) {
        Long cateId = commonCategoryIds.stream().findFirst().orElse(null);
        if (cateId != null) {
            List<CmsQuestionAssignDO> questionAssigns = cmsQuestionAssignMapper.selectLists(cateId, subjectId, null, null);

            if (CollUtil.isNotEmpty(questionAssigns)) {
                List<CmsQuestionAssignDO> newQuestionAssigns = new ArrayList<>();
                for (Long id : categoryIds) {
                    for (CmsQuestionAssignDO vo : questionAssigns) {
                        vo.setCategoryId(id);
                        newQuestionAssigns.add(vo);
                    }
                }
                cmsQuestionAssignMapper.insertBatch(newQuestionAssigns);
            }
        }
    }

    // 批量删除旧的关联关系和信息分配
    private void deleteOldAssociations(Long subjectId, Set<Long> categoryIds) {
        for (Long categoryId : categoryIds) {
            cmsColumnSubjectMapper.deleteAssociation(subjectId, categoryId);
            cmsQuestionAssignMapper.deleteByCateIdAndSubjectId(categoryId, subjectId);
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
    public void deleteSubjects(Long id, Long categoryId) {
        // 校验存在
        validateTagsExists(id);
        validateContentExists(id);
        // 校验是否有章节
        CmsChapterDO chapterDO = cmsChapterService.getChapterBySubjectId(id);
        if (chapterDO != null) {
            throw exception(CMS_SUBJECT_HAS_CHAPTER);
        }
        //解除和栏目的关系
        cmsColumnSubjectMapper.deleteAssociation(id, null);
        //// 更新信息的分配状态 (目前是存在信息则不删除)
        //List<Long> infoIds = cmsQuestionAssignMapper.selectList(id, null)
        //        .stream()
        //        .map(CmsQuestionAssignDO::getInfoId)
        //        .toList();
        //if(CollUtil.isNotEmpty(infoIds)){
        //    cmsContentMapper.updateSubjectedStatus(infoIds, 0);
        //}
        ////解除和信息的分配关系
        //cmsQuestionAssignMapper.updateByCateIdAndSubId(categoryId, id);
        // 重新查询是否还有其他关联关系
        int count = cmsColumnSubjectMapper.countBySubjectId(id);
        if (count == 0) {
            // 删除
            cmsSubjectMapper.deleteById(id);
        }
    }

    private void validateTagsExists(Long id) {
        if (cmsSubjectMapper.selectById(id) == null) {
            throw exception(CMS_SUBJECT_NOT_EXISTS);
        }
    }

    private void validateContentExists(Long id) {
        List<CmsQuestionAssignDO> objects = cmsQuestionAssignMapper.selectLists(null, id, null, null);
        if (CollUtil.isNotEmpty(objects)) {
            throw exception(CMS_SUBJECT_HAS_CONTENT);
        }
    }

    @Override
    public CmsSubjectDO getSubjects(Long id) {
        return cmsSubjectMapper.selectById(id);
    }

    @Override
    public List<CmsSubjectSimpleRespVO> getSubjectsList(Long siteId) {
        CmsSubjectReqVO reqVO = new CmsSubjectReqVO().setSiteId(siteId);
        return BeanUtils.toBean(cmsSubjectMapper.selectList(reqVO), CmsSubjectSimpleRespVO.class);

    }


    // 批量关联科目和栏目
    private void handleAssociatedSubjects(List<Long> subjectIds, Long categoryId) {
        if (CollUtil.isEmpty(subjectIds)) {
            throw exception(CMS_SUBJECT_ASSOCIATION_EMPTY);
        }
        cmsColumnSubjectMapper.insertAssociated(subjectIds, categoryId);
    }

    private void handleAssociatedCategory(Long subjectId, List<Long> categoryIds) {
        if (CollUtil.isNotEmpty(categoryIds)) {
            cmsColumnSubjectMapper.insertAssociatedCategory(subjectId, categoryIds);
        }
    }


    private Long validateSubjectNameExists(String subjectName, Long siteId) {
        CmsSubjectDO subject = cmsSubjectMapper.validateNameExists(subjectName, siteId);
        if (subject != null && subject.getDeleted()) {
            cmsSubjectMapper.recycleSubject(subject.getId());
            return subject.getId();
        } else if (subject != null) {
            throw exception(CMS_SUBJECT_NAME_EXISTS);
        }
        return null;
    }

    @Override
    public List<CmsSubjectTreeVO> getSubjectGroupByCategory(Long siteId) {
        List<CmsSubjectListVO> list = cmsSubjectMapper.selectListWithCateInfo(siteId);
        // 1. 按 categoryId 分组
        Map<Long, List<CmsSubjectListVO>> groupedByCategory = list.stream()
                .collect(Collectors.groupingBy(CmsSubjectListVO::getCategoryId));

        // 2. 将分组结果转换为 List<CmsSubjectTreeVO>
        return groupedByCategory.entrySet().stream()
                .map(entry -> {
                    Long categoryId = entry.getKey();
                    List<CmsSubjectListVO> subjects = entry.getValue();
                    // 2.1 将 CmsSubjectListVO 转换为 CmsSubjectTreeVO
                    List<CmsSubjectTreeVO> subjectVs = BeanUtils.toBean(subjects, CmsSubjectTreeVO.class);

                    // 2.2 构建 CmsSubjectTreeVO
                    CmsSubjectTreeVO columnSubjectVO = new CmsSubjectTreeVO();
                    columnSubjectVO.setId(String.valueOf(categoryId));
                    columnSubjectVO.setName(subjects.getFirst().getCategoryName()); // 使用分组中第一个的分类名
                    columnSubjectVO.setChildren(subjectVs);

                    return columnSubjectVO;
                })
                .collect(Collectors.toList());

    }


    @Override
    public List<CmsSubjectRespVO> getSubjectListByCateId(CmsSubjectReqVO reqVO) {
        // 获取科目信息
        List<CmsSubjectRespVO> respVO = self.getSubjectsByCateId(reqVO.getCategoryId());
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
    @TenantIgnore
    public List<CmsSubjectRespVO> getSubjectsByCateId(Long categoryId) {
        return cmsSubjectMapper.getSubjectsByCateId(categoryId);
    }

    @Override
    public List<CmsSubjectTreeVO> getSubjectTree(Long categoryId) {
        // 获取科目信息
        List<CmsSubjectRespVO> subjects = self.getSubjectsByCateId(categoryId);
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
    @Transactional(rollbackFor = Exception.class)
    public CmsSubjectTreeSaveRespVO addClassifications(CmsSubjectTreeSaveVO createReqVO) {
        // 创建和插入科目，插入前检查是否已存在
        Long subjectId = createReqVO.getSubjectId();
        Long chapterId = createReqVO.getChapterId();

        if (subjectId == 0) {
            CmsSubjectSaveReqVO subjectVO = new CmsSubjectSaveReqVO()
                    .setName(createReqVO.getSubjectName())
                    .setCategoryId(createReqVO.getCategoryId())
                    .setSiteId(createReqVO.getSiteId())
                    .setIsDefault(createReqVO.getIsDefault());
            subjectId = createSubjects(subjectVO);
        }

        // 创建和插入章节
        if (chapterId == 0 && (createReqVO.getChapterName() != null && !createReqVO.getChapterName().isEmpty())) {
            CmsChapterSaveReqVO chapterVO = new CmsChapterSaveReqVO()
                    .setName(createReqVO.getChapterName())
                    .setSubjectId(subjectId)
                    .setSiteId(createReqVO.getSiteId());
            chapterId = cmsChapterService.createChapter(chapterVO);
        }

        Long sectionId = 0L;
        if (createReqVO.getSectionName() != null && !createReqVO.getSectionName().isEmpty()) {
            // 创建和插入小节
            CmsSectionSaveReqVO sectionVO = new CmsSectionSaveReqVO()
                    .setChapterId(chapterId)
                    .setName(createReqVO.getSectionName())
                    .setSiteId(createReqVO.getSiteId());

            sectionId = cmsSectionService.createSection(sectionVO);
        }


        // 返回响应对象
        return new CmsSubjectTreeSaveRespVO()
                .setSubjectId(subjectId)
                .setChapterId(chapterId)
                .setSectionId(sectionId);
    }

    //向数据库添加新的科目信息
    private Long createNewSubject(CmsSubjectSaveReqVO createReqVO) {
        CmsSubjectDO createObj = BeanUtils.toBean(createReqVO, CmsSubjectDO.class);
        cmsSubjectMapper.insert(createObj);
        if (createReqVO.getCategoryId() != null && createReqVO.getCategoryId() > 0) {
            self.createColumnSubjectAss(createObj.getId(), createReqVO.getCategoryId());
        }
        return createObj.getId();
    }

    //已经有同名科目存在的时候，检查是否已经建立相应的栏目和科目关系
    @Override
    @TenantIgnore
    public Long handleExistingSubject(CmsSubjectSaveReqVO createReqVO, CmsSubjectDO existingSubject) {
        Optional<CmsColumnSubjectDO> columnSubject = Optional.ofNullable(
                cmsColumnSubjectMapper.selectOne(createReqVO.getCategoryId(), existingSubject.getId()));

        if (columnSubject.isEmpty()) {
            self.createColumnSubjectAss(existingSubject.getId(), createReqVO.getCategoryId());
        }
        return existingSubject.getId();
    }
    //创建栏目和科目之间的关联

    @Override
    @TenantIgnore
    public void createColumnSubjectAss(Long subjectId, Long categoryId) {
        cmsColumnSubjectMapper.createColumnSubjectAssociation(subjectId, categoryId);
    }


    @Override
    @TenantIgnore
    public void deleteAssociationByCateId(Long subjectId) {
        cmsColumnSubjectMapper.deleteAssociationByCateId(subjectId);
    }


    private CmsSubjectTreeVO createTreeNode(String prefix, Long id, String name, List<CmsSubjectTreeVO> children) {
        return new CmsSubjectTreeVO()
                .setId(prefix + id + ":" + name)
                .setName(name)
                .setChildren(children);
    }

    // 创建单个科目
    private Long createSubject(CmsSubjectDO subject, Long categoryId) {
        Long id = validateSubjectNameExists(subject.getName(), subject.getSiteId());
        if (id == null) {
            cmsSubjectMapper.insert(subject);
            return subject.getId();
        }
        subject.setId(id);
        cmsSubjectMapper.updateById(subject);
        return id;
    }

}