package cn.iocoder.yudao.module.cms.service.chapter;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.module.cms.controller.admin.section.vo.CmsSectionSaveReqVO;
import cn.iocoder.yudao.module.cms.controller.app.chapter.vo.AppCmsChapterRespVO;
import cn.iocoder.yudao.module.cms.controller.app.chapter.vo.AppCmsChapterTotal;
import cn.iocoder.yudao.module.cms.controller.app.chapter.vo.AppCmsSectionTotal;
import cn.iocoder.yudao.module.cms.controller.app.chapter.vo.AppMistakeChapterReqVO;
import cn.iocoder.yudao.module.cms.controller.app.section.vo.AppCmsSectionRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsQuestionAssignDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.section.CmsSectionDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsQuestionAssignMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.section.CmsSectionMapper;
import cn.iocoder.yudao.module.cms.dal.redis.RedisKeyConstants;
import cn.iocoder.yudao.module.cms.service.section.CmsSectionService;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.formula.functions.T;
import org.apache.velocity.runtime.directive.contrib.For;
import org.checkerframework.checker.units.qual.A;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.cms.controller.admin.chapter.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.chapter.CmsChapterDO;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.chapter.CmsChapterMapper;

import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 章节 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
@Slf4j
public class CmsChapterServiceImpl implements CmsChapterService {

    @Resource
    private CmsChapterMapper cmsChapterMapper;

    @Resource
    private CmsSectionMapper cmsSectionMapper;

    @Resource
    private CmsContentMapper cmsContentMapper;

    @Resource
    private CmsSectionService cmsSectionService;

    @Resource
    private CmsQuestionAssignMapper cmsQuestionAssignMapper;

    @Override
    public Long createChapter(CmsChapterSaveReqVO createReqVO) {
        // 检查是否存在同名内容
        CmsChapterDO existingChapter = cmsChapterMapper.selectOne(
                CmsChapterDO::getSubjectId, createReqVO.getSubjectId(),
                CmsChapterDO::getName, createReqVO.getName()
        );
        // 插入
        if (existingChapter == null) {
            CmsChapterDO chapterDO = BeanUtils.toBean(createReqVO, CmsChapterDO.class);
            cmsChapterMapper.insert(chapterDO);
            return chapterDO.getId();
        } else {
            return existingChapter.getId();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean createChapterBatch(List<CmsChapterSaveReqVO> createReqVO) {
        for (CmsChapterSaveReqVO reqVO : createReqVO) {
            Long chapterId = createChapter(reqVO);
            List<CmsSectionSaveReqVO> sections = reqVO.getSections();
            if (CollUtil.isNotEmpty(sections)) {
                // 批量创建小节
                sections.forEach(section -> section.setChapterId(chapterId));
                cmsSectionService.createSectionBatch(sections);
            }
        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateChapter(CmsChapterSaveReqVO updateReqVO) {
        // 校验存在
        validateCmsChapterExists(updateReqVO.getId());
        // 更新
        CmsChapterDO updateObj = BeanUtils.toBean(updateReqVO, CmsChapterDO.class);
        cmsChapterMapper.updateById(updateObj);
        // 同步更新信息分配表中的章节名
        cmsContentMapper.updateChapterName(updateReqVO.getId(), updateReqVO.getName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteChapter(Long id) {
        // 校验存在
        validateCmsChapterExists(id);
        // 校验是否有绑定的题目
        validateContentExists(id);
        // 校验是否有小节
        Optional<CmsSectionDO> sectionDO = Optional.ofNullable(cmsSectionMapper.selectOne(CmsSectionDO::getChapterId, id));
        if (sectionDO.isEmpty()) {
            // 删除
            cmsChapterMapper.deleteById(id);
        } else {
            throw exception(CMS_CHAPTER_HAS_SECTION);
        }
    }

    private void validateCmsChapterExists(Long id) {
        if (cmsChapterMapper.selectById(id) == null) {
            throw exception(CMS_CHAPTER_NOT_EXISTS);
        }
    }

    private void validateContentExists(Long id){
        List<CmsQuestionAssignDO> objects = cmsQuestionAssignMapper.selectLists(null, null, id, null);
        if (CollUtil.isNotEmpty(objects)) {
            throw exception(CMS_CHAPTER_HAS_CONTENT);
        }
    }

    @Override
    public CmsChapterDO getColumnChapter(Long id) {
        return cmsChapterMapper.selectById(id);
    }

    @Override
    public List<CmsChapterDO> getChapterList() {
        return cmsChapterMapper.selectListForTree();
    }

    @Override
    public CmsChapterDO getChapterBySubjectId(Long id) {
        return cmsChapterMapper.selectOne(CmsChapterDO::getSubjectId, id);
    }

    @Override
    //@Cacheable(cacheNames = RedisKeyConstants.EXERCISE_CATEGORY, key = "#subjectId", unless = "#result == null")
    public List<AppCmsChapterRespVO> getChapterListBySubjectId(Long subjectId) {
        List<CmsChapterDO> chapterList = cmsChapterMapper.selectListBySubjectId(subjectId);

        // 获取所有章节的ID列表
        List<Long> chapterIds = chapterList.stream()
                .map(CmsChapterDO::getId)
                .toList();

        List<CmsSectionDO> allSections = cmsSectionService.getSectionListByChapterIds(chapterIds);

        List<Long> sectionIds = allSections.stream()
                .map(CmsSectionDO::getId)
                .toList();

        // 批量获取题目数量
        Map<Long, Object> chapterIdToTotalMap = cmsContentMapper.selectTotalCountByChapterIds(chapterIds);
        Map<Long, Object> sectionIdToTotalMap = cmsContentMapper.selectTotalCountBySectionIds(sectionIds);

        // 按章节分组的小节
        List<AppCmsSectionRespVO> sectionResp = allSections.stream().map(section -> {
            AppCmsSectionRespVO sections = BeanUtils.toBean(section, AppCmsSectionRespVO.class);
            Object obj = sectionIdToTotalMap.get(section.getId());
            AppCmsSectionTotal object = BeanUtils.toBean(obj, AppCmsSectionTotal.class);
            if (object != null) {
                sections.setTotal(object.getTotal());
            } else {
                sections.setTotal(0L);
            }

            return sections;
        }).toList();
        Map<Long, List<AppCmsSectionRespVO>> sectionsByChapter = sectionResp.stream()
                .collect(Collectors.groupingBy(AppCmsSectionRespVO::getChapterId));

        // 转换为响应对象并设置题目数量
        return chapterList.stream()
                .map(chapter -> {
                    AppCmsChapterRespVO respVO = BeanUtils.toBean(chapter, AppCmsChapterRespVO.class);
                    Object obj = chapterIdToTotalMap.get(chapter.getId());
                    AppCmsChapterTotal object = BeanUtils.toBean(obj, AppCmsChapterTotal.class);
                    if( object != null){
                        respVO.setTotal(object.getTotal());
                        respVO.setSectionList(sectionsByChapter.get(chapter.getId()));
                    }
                    return respVO;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<AppCmsChapterRespVO> getMistakesChapterList(AppMistakeChapterReqVO reqVO) {
        // 初始化返回结果列表
        List<AppCmsChapterRespVO> resp = new ArrayList<>();
        // 获取所有section列表，包含错题统计信息
        List<AppCmsSectionRespVO> sectionRespVOList = cmsSectionService.getMistakesSectionList(reqVO);
        // 以 chapterId 为键，将属于同一章节的所有 sections 分组
        Map<Long, List<AppCmsSectionRespVO>> chapterSectionMap = sectionRespVOList.stream()
                .collect(Collectors.groupingBy(AppCmsSectionRespVO::getChapterId));

        // 计算每个章节的错题总数
        Map<Long, Long> chapterMistakeCountMap = sectionRespVOList.stream()
                .collect(Collectors.groupingBy(
                        AppCmsSectionRespVO::getChapterId,
                        Collectors.summingLong(AppCmsSectionRespVO::getTotal)
                ));

        // 遍历章节错题统计，并将章节信息和其关联的section列表封装到结果中
        chapterMistakeCountMap.forEach((chapterId, mistakeCount) -> {
            List<AppCmsSectionRespVO> sectionList = chapterSectionMap.get(chapterId);
            if (sectionList != null && !sectionList.isEmpty()) {
                // 用于获取章节名
                AppCmsSectionRespVO firstSection = sectionList.getFirst();

                AppCmsChapterRespVO vo = new AppCmsChapterRespVO()
                        .setId(chapterId)
                        .setName(firstSection.getChapterName())
                        .setTotal(mistakeCount)
                        .setSectionList(sectionList);

                resp.add(vo);
            }
        });

        return resp;
    }


}