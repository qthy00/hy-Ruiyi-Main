package cn.iocoder.yudao.module.cms.service.chapter;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.controller.admin.chapter.vo.CmsChapterSaveReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.section.vo.CmsSectionSaveReqVO;
import cn.iocoder.yudao.module.cms.controller.app.chapter.vo.AppCmsChapterRespVO;
import cn.iocoder.yudao.module.cms.controller.app.chapter.vo.AppCmsChapterSimpleRespVO;
import cn.iocoder.yudao.module.cms.controller.app.chapter.vo.AppMistakeChapterReqVO;
import cn.iocoder.yudao.module.cms.controller.app.section.vo.AppCmsSectionRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.chapter.CmsChapterDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentAssignDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.section.CmsSectionDO;
import cn.iocoder.yudao.module.cms.dal.dto.CmsChapterDTO;
import cn.iocoder.yudao.module.cms.dal.dto.CmsChapterStatDTO;
import cn.iocoder.yudao.module.cms.dal.dto.CmsSubjectStatDTO;
import cn.iocoder.yudao.module.cms.dal.mysql.chapter.CmsChapterMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentAssignMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.section.CmsSectionMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.subject.CmsSubjectMapper;
import cn.iocoder.yudao.module.cms.service.section.CmsSectionService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.*;
import java.util.function.Function;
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
    private CmsSubjectMapper cmsSubjectMapper;

    @Resource
    private CmsChapterMapper cmsChapterMapper;

    @Resource
    private CmsSectionMapper cmsSectionMapper;

    @Resource
    private CmsSectionService cmsSectionService;

    @Resource
    private CmsContentAssignMapper cmsContentAssignMapper;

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
            chapterDO.setId(IdUtils.getSnowflakeId());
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
        if (!updateReqVO.getName().equals(updateObj.getName())) {
            cmsContentAssignMapper.updateChapterName(updateReqVO.getId(), updateReqVO.getName());
        }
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
        Long count = cmsContentAssignMapper.selectCount(CmsContentAssignDO::getChapterId, id);
        if (count > 0) {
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
        return cmsChapterMapper.selectFirstOne(CmsChapterDO::getSubjectId, id);
    }

    @Override
//    @Cacheable(cacheNames = RedisKeyConstants.EXERCISE_CATEGORY, key = "#subjectId", unless = "#result == null")
    public List<AppCmsChapterRespVO> getChapterListBySubjectId(Long subjectId) {
        List<CmsChapterDTO> clist = cmsChapterMapper.selectListWithTotalBySubjectId(subjectId);
        if (clist.isEmpty()) {
            return Collections.emptyList();
        }
        List<AppCmsChapterRespVO> chapterList = BeanUtils.toBean(clist, AppCmsChapterRespVO.class);
        // 提取所有章节ID
        List<Long> chapterIds = chapterList.stream()
                .map(AppCmsChapterRespVO::getId)
                .toList();
        // 2. 查询小节
        List<AppCmsSectionRespVO> allSections = cmsSectionMapper.selectListWithTotalByChapterIds(chapterIds);

        Map<Long, List<AppCmsSectionRespVO>> sectionsByChapterId = allSections.stream()
                .collect(Collectors.groupingBy(AppCmsSectionRespVO::getChapterId));

        // 将分组后的小节列表设置到对应的章节中
        chapterList.forEach(chapter ->
                chapter.setSectionList(sectionsByChapterId.getOrDefault(chapter.getId(), Collections.emptyList()))
        );
        return chapterList;
    }


    @Override
    public List<AppCmsChapterSimpleRespVO> getListBySubIdWithoutSection(Long subjectId, Long userId) {
        List<CmsChapterDTO> chapterList = cmsChapterMapper.selectListWithTotalBySubjectId(subjectId);
        if (chapterList.isEmpty()) {
            // 科目下题目数量
            Long total = cmsContentAssignMapper.selectCount(CmsContentAssignDO::getSubjectId, subjectId);
            if(total == 0) {
                return Collections.emptyList();
            }
            CmsSubjectStatDTO subjectStat = cmsSubjectMapper.statsBySubjectId(subjectId, userId);

            // 科目下无章节，则新建一个章节存放科目下的所有题目
            AppCmsChapterSimpleRespVO vo = new AppCmsChapterSimpleRespVO();
            vo.setId(-1L);
            vo.setName(StrUtils.isNotEmpty(subjectStat.getSubjectName()) ? subjectStat.getSubjectName() : "通用");
            vo.setTotal(total);
            vo.setSectionCount(0L);
            vo.setCompletedCount(subjectStat.getDoneCount());
            vo.setAccuracyRate(subjectStat.getCorrectRate());
            return List.of( vo);
        }
        List<Long> chapterIds = chapterList.stream()
                .map(CmsChapterDTO::getId)
                .toList();
        // 一次性查询所有章节的小节数量（关键优化）
        List<Map<String, Object>> countList = cmsSectionMapper.selectSectionCountByChapterIds(chapterIds);

        // 转换为Map<chapterId, sectionCount>
        Map<Long, Long> sectionCountMap = new HashMap<>();
        for (Map<String, Object> countMap : countList) {
            Long chapterId = ((Number) countMap.get("chapterId")).longValue();
            Long sectionCount = ((Number) countMap.get("sectionCount")).longValue();
            sectionCountMap.put(chapterId, sectionCount);
        }

        Map<Long, CmsChapterStatDTO> chapterDoneCountMap;
        // 已完成的题目数量
        if(IdUtils.validate(userId)){
            List<CmsChapterStatDTO> statsList = cmsChapterMapper.statsByChapterIds(chapterIds, userId);
            chapterDoneCountMap = statsList.stream()
                    .collect(Collectors.toMap(CmsChapterStatDTO::getChapterId, Function.identity()));
        } else {
            chapterDoneCountMap = new HashMap<>();
        }

        return chapterList.stream()
                .map(chapter -> {
                    AppCmsChapterSimpleRespVO vo = BeanUtils.toBean(chapter, AppCmsChapterSimpleRespVO.class);
                    vo.setSectionCount(sectionCountMap.getOrDefault(chapter.getId(), 0L));
                    CmsChapterStatDTO stat = chapterDoneCountMap.get(chapter.getId());
                    vo.setCompletedCount(stat != null ? stat.getDoneCount() : 0L);
                    vo.setAccuracyRate(stat != null ? stat.getCorrectRate() : 0.0);
                    return vo;
                }).toList();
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
                AppCmsSectionRespVO firstSection = sectionList.get(0);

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