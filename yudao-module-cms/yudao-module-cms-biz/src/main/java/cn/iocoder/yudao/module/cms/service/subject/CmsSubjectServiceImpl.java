package cn.iocoder.yudao.module.cms.service.subject;

import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.cms.controller.admin.chapter.vo.CmsChapterSaveReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.section.vo.CmsSectionSaveReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.chapter.CmsChapterDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnSubjectDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.section.CmsSectionDO;
import cn.iocoder.yudao.module.cms.dal.mysql.chapter.CmsChapterMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.column.CmsColumnSubjectMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.section.CmsSectionMapper;
import cn.iocoder.yudao.module.cms.service.chapter.CmsChapterService;
import cn.iocoder.yudao.module.cms.service.section.CmsSectionService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.cms.dal.dataobject.subject.CmsSubjectDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.subject.CmsSubjectMapper;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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
public class CmsSubjectServiceImpl implements CmsSubjectService {

    @Resource
    private CmsSubjectMapper cmsSubjectMapper;

    @Resource
    private CmsColumnSubjectMapper cmsColumnSubjectMapper;

    @Resource
    private CmsChapterService cmsChapterService;
    @Resource
    private CmsSectionService cmsSectionService;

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
            return handleExistingSubject(createReqVO, existingSubject);
        }
    }


    @Override
    public void updateTags(CmsSubjectSaveReqVO updateReqVO) {
        // 校验存在
        validateTagsExists(updateReqVO.getId());
        // 更新
        CmsSubjectDO updateObj = BeanUtils.toBean(updateReqVO, CmsSubjectDO.class);
        cmsSubjectMapper.updateById(updateObj);
    }

    @Override
    public void deleteTags(Long id) {
        // 校验存在
        validateTagsExists(id);
        // 删除
        cmsSubjectMapper.deleteById(id);
    }

    private void validateTagsExists(Long id) {
        if (cmsSubjectMapper.selectById(id) == null) {
            throw exception(INFO_EXAM_SUBJECT_NOT_EXISTS);
        }
    }

    @Override
    public CmsSubjectDO getSubjects(Long id) {
        return cmsSubjectMapper.selectById(id);
    }

    @Override
    public PageResult<CmsSubjectDO> getTagsPage(CmsSubjectPageReqVO pageReqVO) {
        return cmsSubjectMapper.selectPage(pageReqVO);
    }


    @Override
    @TenantIgnore
    public List<CmsSubjectRespVO> getSubjectsByCateId(Long categoryId) {
        return cmsSubjectMapper.getSubjectsByCateId(categoryId);
    }

    @Override
    @TenantIgnore
    public List<CmsSubjectTreeVO> getSubjectTree(Long categoryId) {
        // 获取科目信息
        List<CmsSubjectRespVO> subjects = getSubjectsByCateId(categoryId);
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

        if(subjectId == 0){
            CmsSubjectSaveReqVO subjectVO = new CmsSubjectSaveReqVO()
                    .setName(createReqVO.getSubjectName())
                    .setCategoryId(createReqVO.getCategoryId())
                    .setSiteId(createReqVO.getSiteId())
                    .setIsDefault(createReqVO.getIsDefault());
            subjectId = createSubjects(subjectVO);
        }

        // 创建和插入章节
        if(chapterId == 0){
            CmsChapterSaveReqVO chapterVO = new CmsChapterSaveReqVO()
                    .setName(createReqVO.getChapterName())
                    .setSubjectId(subjectId)
                    .setSiteId(createReqVO.getSiteId());
            chapterId = cmsChapterService.createChapter(chapterVO);
        }

        // 创建和插入小节
        CmsSectionSaveReqVO sectionVO = new CmsSectionSaveReqVO()
                .setChapterId(chapterId)
                .setName(createReqVO.getSectionName())
                .setSiteId(createReqVO.getSiteId());

        Long sectionId = cmsSectionService.createSection(sectionVO);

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
        createColumnSubjectAssociation(createObj.getId(), createReqVO.getCategoryId());
        return createObj.getId();
    }
    //已经有同名科目存在的时候，检查是否已经建立相应的栏目和科目关系
    private Long handleExistingSubject(CmsSubjectSaveReqVO createReqVO, CmsSubjectDO existingSubject) {
        Optional<CmsColumnSubjectDO> columnSubject = Optional.ofNullable(
                cmsColumnSubjectMapper.selectOne(createReqVO.getCategoryId(), existingSubject.getId()));

        if (columnSubject.isEmpty()) {
            createColumnSubjectAssociation(existingSubject.getId(), createReqVO.getCategoryId());
        }
        return existingSubject.getId();
    }
    //创建栏目和科目之间的关联
    private void createColumnSubjectAssociation(Long subjectId, Long categoryId) {
        cmsColumnSubjectMapper.createColumnSubjectAssociation(subjectId, categoryId);
    }

    private CmsSubjectTreeVO createTreeNode(String prefix, Long id, String name, List<CmsSubjectTreeVO> children) {
        return new CmsSubjectTreeVO()
                .setId(prefix + id + ":" + name)
                .setName(name)
                .setChildren(children);
    }
}