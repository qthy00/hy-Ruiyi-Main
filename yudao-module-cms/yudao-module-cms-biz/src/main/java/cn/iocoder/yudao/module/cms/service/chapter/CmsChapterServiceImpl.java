package cn.iocoder.yudao.module.cms.service.chapter;

import cn.iocoder.yudao.module.cms.controller.admin.section.vo.CmsSectionRespVO;
import cn.iocoder.yudao.module.cms.controller.app.chapter.vo.AppCmsChapterRespVO;
import cn.iocoder.yudao.module.cms.controller.app.chapter.vo.AppCmsChapterTotal;
import cn.iocoder.yudao.module.cms.controller.app.chapter.vo.AppCmsSectionTotal;
import cn.iocoder.yudao.module.cms.controller.app.section.vo.AppCmsSectionRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.section.CmsSectionDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.section.CmsSectionMapper;
import cn.iocoder.yudao.module.cms.service.section.CmsSectionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.cms.controller.admin.chapter.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.chapter.CmsChapterDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.chapter.CmsChapterMapper;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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
        }else{
            return existingChapter.getId();
        }
    }

    @Override
    public void updateChapter(CmsChapterSaveReqVO updateReqVO) {
        // 校验存在
        validateCmsChapterExists(updateReqVO.getId());
        // 更新
        CmsChapterDO updateObj = BeanUtils.toBean(updateReqVO, CmsChapterDO.class);
        cmsChapterMapper.updateById(updateObj);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteChapter(Long id) {
        // 校验存在
        validateCmsChapterExists(id);
        // 校验是否有小节
        Optional<CmsSectionDO> sectionDO = Optional.ofNullable(cmsSectionMapper.selectOne(CmsSectionDO::getChapterId, id));
        if(sectionDO.isEmpty()){
            // 删除
            cmsChapterMapper.deleteById(id);
        }else{
            throw exception(CMS_CHAPTER_HAS_SECTION);
        }
    }

    private void validateCmsChapterExists(Long id) {
        if (cmsChapterMapper.selectById(id) == null) {
            throw exception(CMS_CHAPTER_NOT_EXISTS);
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
    public List<AppCmsChapterRespVO> getChapterListBySubjectId(Long subjectId) {
        List<CmsChapterDO> chapterList = cmsChapterMapper.selectListBySubjectId(subjectId);
        List<CmsSectionDO> allSections = cmsSectionService.getSectionList();

        // 获取所有章节的ID列表
        List<Long> chapterIds = chapterList.stream()
                .map(CmsChapterDO::getId)
                .toList();

        List<Long> sectionIds = allSections.stream()
                .map(CmsSectionDO::getId)
                .toList();

        // 批量获取题目数量
        Map<Long, Object> chapterIdToTotalMap = cmsContentMapper.selectTotalCountByChapterIds(chapterIds);
        Map<Long, Object> sectionIdToTotalMap = cmsContentMapper.selectTotalCountBySectionIds(sectionIds);

        log.info("chapterIdToTotalMap:{}", chapterIdToTotalMap);
        log.info("sectionIdToTotalMap:{}", sectionIdToTotalMap);
        // 按章节分组的小节
        List<AppCmsSectionRespVO> sectionResp = allSections.stream().map(section->{
                    AppCmsSectionRespVO sections = BeanUtils.toBean(section, AppCmsSectionRespVO.class);
                    Object obj = sectionIdToTotalMap.get(section.getId());
                    AppCmsSectionTotal object = BeanUtils.toBean(obj, AppCmsSectionTotal.class);
                if (object != null) {
                    sections.setTotal(object.getTotal());
                }else{
                    sections.setTotal(0L);
                }

                return sections;
                }).toList();
        Map<Long, List<AppCmsSectionRespVO>> sectionsByChapter = sectionResp.stream()
                .collect(Collectors.groupingBy(AppCmsSectionRespVO::getChapterId));


        log.info("sectionsByChapter:{}", sectionsByChapter);
        // 转换为响应对象并设置题目数量
        return chapterList.stream()
                .map(chapter -> {
                    AppCmsChapterRespVO respVO = BeanUtils.toBean(chapter, AppCmsChapterRespVO.class);
                    Object obj = chapterIdToTotalMap.get(chapter.getId());
                    AppCmsChapterTotal  object= BeanUtils.toBean(obj, AppCmsChapterTotal.class);
                    respVO.setTotal(object.getTotal());
                    respVO.setSectionList(sectionsByChapter.get(chapter.getId()));
                    return respVO;
                })
                .collect(Collectors.toList());
    }
}