package cn.iocoder.yudao.module.cms.service.content.question;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.chapter.CmsChapterDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.section.CmsSectionDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.subject.CmsSubjectDO;
import cn.iocoder.yudao.module.cms.service.chapter.CmsChapterService;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.section.CmsSectionService;
import cn.iocoder.yudao.module.cms.service.subject.CmsSubjectService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.*;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.DATA_NOT_FOUND_BY_ID;

/**
 * @author Lilia
 * @Description 补全题目归属信息
 * @date 2025/10/29 19:23
 **/
@Slf4j
@Component
@RequiredArgsConstructor
public class ClassificationCompleter {

    private final CmsColumnService categoryService;
    private final CmsSubjectService subjectService;
    private final CmsChapterService chapterService;
    private final CmsSectionService sectionService;


    /**
     * 补全分类列表中的所有层级信息（支持多分类拆分）
     * @param classifications 需要补全的分类列表
     * @return 补全并拆分后的分类列表
     */
    public List<CmsClassificationsReqVO> completeClassifications(List<CmsClassificationsReqVO> classifications) {
        if (classifications == null || classifications.isEmpty()) {
            return Collections.emptyList();
        }
        // 遍历每个分类对象，逐个补全
        List<CmsClassificationsReqVO> resultList = new ArrayList<>();
        for (CmsClassificationsReqVO vo : classifications) {
            if (vo == null) {
                continue;
            }
            List<CmsClassificationsReqVO> splitVOs = completeSingleClassification(vo);
            resultList.addAll(splitVOs);
        }
        return resultList;
    }

    /**
     * 补全单个分类对象的层级信息
     * @param originalVo 需要补全的分类对象
     */
    private List<CmsClassificationsReqVO> completeSingleClassification(CmsClassificationsReqVO originalVo) {
        // 1. 深拷贝原始对象，避免修改输入参数
        CmsClassificationsReqVO vo = new CmsClassificationsReqVO();
        BeanUtils.copyProperties(originalVo, vo);

        // 2. 补全小节→章节信息
        completeSectionToChapter(vo);

        // 3. 补全章节→科目信息
        completeChapterToSubject(vo);

        // 4. 处理科目→分类信息（含多分类拆分）
        return completeSubjectToCategory(vo);

    }

    /**
     * 补全小节信息并关联章节
     */
    private void completeSectionToChapter(CmsClassificationsReqVO vo) {
        // 仅当sectionId有效，且小节名称为空或章节ID无效时才补全
        if (IdUtils.validate(vo.getSectionId())
                && (StringUtils.isBlank(vo.getSectionName()) || !IdUtils.validate(vo.getChapterId()))) {

            CmsSectionDO section = sectionService.getColumnSection(vo.getSectionId());
            if (section == null) {
                throw exception(DATA_NOT_FOUND_BY_ID, "归属信息中的 sectionId", vo.getSectionId());
            }

            vo.setSectionName(section.getName());
            // 章节ID为空时，从节信息中获取
            if (!IdUtils.validate(vo.getChapterId())) {
                vo.setChapterId(section.getChapterId());
            }
        }
    }

    /**
     * 补全章节信息并关联科目
     */
    private void completeChapterToSubject(CmsClassificationsReqVO vo) {
        // 仅当chapterId有效，且章节名称为空或科目ID无效时才补全
        if (IdUtils.validate(vo.getChapterId())
                && (StringUtils.isBlank(vo.getChapterName()) || !IdUtils.validate(vo.getSubjectId()))) {

            CmsChapterDO chapter = chapterService.getColumnChapter(vo.getChapterId());
            if (chapter == null) {
                throw exception(DATA_NOT_FOUND_BY_ID, "归属信息中的 chapterId", vo.getChapterId());
            }

            vo.setChapterName(chapter.getName());
            // 科目ID为空时，从章节信息中获取
            if (!IdUtils.validate(vo.getSubjectId())) {
                vo.setSubjectId(chapter.getSubjectId());
            }
        }
    }

    /**
     * 补全科目信息并处理多分类拆分
     */
    private List<CmsClassificationsReqVO> completeSubjectToCategory(CmsClassificationsReqVO vo) {
        List<CmsClassificationsReqVO> resultList = new ArrayList<>();

        // 场景1：无有效科目ID，直接返回原始对象（保留手动输入的分类信息）
        if (!IdUtils.validate(vo.getSubjectId())) {
            // 若有分类ID，补全分类名称
            if (IdUtils.validate(vo.getCategoryId()) && StringUtils.isBlank(vo.getCategoryName())) {
                CmsColumnDO category = categoryService.getCatalog(vo.getCategoryId());
                if (category != null) {
                    vo.setCategoryName(category.getName());
                }
            }
            resultList.add(vo);
            return resultList;
        }

        // 场景2：有有效科目ID，查询科目信息
        CmsSubjectDO subject = subjectService.getSubjects(vo.getSubjectId());
        if (subject == null) {
            throw exception(DATA_NOT_FOUND_BY_ID, "归属信息中的 subjectId", vo.getSubjectId());
        }
        vo.setSubjectName(subject.getName());

        // 校验科目关联的分类ID列表
        List<Long> categoryIds = subject.getCategoryIds();
        if (CollUtil.isEmpty(categoryIds)) {
            throw exception(DATA_NOT_FOUND_BY_ID, "无关联栏目（subjectId）", vo.getSubjectId());
        }

        // 查询分类信息并拆分
        Map<Long, CmsColumnDO> catalogMap = categoryService.getCatalogMap(new HashSet<>(categoryIds));
        for (Long categoryId : categoryIds) {
            CmsColumnDO catalog = catalogMap.get(categoryId);
            if (catalog == null) {
                // 跳过无效分类（或根据业务抛出异常）
                log.warn("分类ID不存在：{}（关联科目ID：{}）", categoryId, vo.getSubjectId());
                continue;
            }

            // 复制原始信息并设置当前分类
            CmsClassificationsReqVO splitVO = new CmsClassificationsReqVO();
            BeanUtils.copyProperties(vo, splitVO);
            splitVO.setCategoryId(catalog.getId());
            splitVO.setCategoryName(catalog.getName());
            resultList.add(splitVO);
        }

        // 若所有分类都无效，抛出异常（避免返回空列表）
        if (resultList.isEmpty()) {
            throw exception(DATA_NOT_FOUND_BY_ID, "无有效关联栏目（subjectId）", vo.getSubjectId());
        }

        return resultList;
    }
}
