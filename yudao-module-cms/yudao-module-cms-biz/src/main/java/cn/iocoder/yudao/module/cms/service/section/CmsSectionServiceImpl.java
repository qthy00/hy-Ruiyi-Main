package cn.iocoder.yudao.module.cms.service.section;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.log.Log;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.CmsSubjectReqVO;
import cn.iocoder.yudao.module.cms.controller.app.chapter.vo.AppMistakeChapterReqVO;
import cn.iocoder.yudao.module.cms.controller.app.section.vo.AppCmsSectionRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.chapter.CmsChapterDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsQuestionAssignDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.subject.CmsSubjectDO;
import cn.iocoder.yudao.module.cms.dal.mysql.chapter.CmsChapterMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsQuestionAssignMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.subject.CmsSubjectMapper;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.cms.controller.admin.section.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.section.CmsSectionDO;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.section.CmsSectionMapper;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 章节下的小节 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
@Slf4j
public class CmsSectionServiceImpl implements CmsSectionService {

    @Resource
    private CmsSectionMapper cmsSectionMapper;

    @Resource
    private CmsContentMapper cmsContentMapper;

    @Resource
    private CmsQuestionAssignMapper cmsQuestionAssignMapper;


    @Override
    public Long createSection(CmsSectionSaveReqVO createReqVO) {
        // 检查是否存在同名内容
        CmsSectionDO existingSection = cmsSectionMapper.selectOne(
                CmsSectionDO::getChapterId, createReqVO.getChapterId(),
                CmsSectionDO::getName, createReqVO.getName()
        );
        // 插入
        if (existingSection == null) {
            CmsSectionDO sectionDO = BeanUtils.toBean(createReqVO, CmsSectionDO.class);
            cmsSectionMapper.insert(sectionDO);
            return sectionDO.getId();
        }else{
            return existingSection.getId();
        }
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean createSectionBatch(List<CmsSectionSaveReqVO> createReqVO) {
        try {
            cmsSectionMapper.insertBatch(BeanUtils.toBean(createReqVO, CmsSectionDO.class));
        }catch (Exception e){
            log.error("批量插入失败: {}", e.getMessage());
            throw exception(CMS_SECTION_EXISTS);
        }
        return true;
    }

    @Override
    public List<CmsSectionDO> getSectionListByChapterIds(List<Long> chapterIds) {
        return cmsSectionMapper.selectListByChapterIds(chapterIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSection(CmsSectionSaveReqVO updateReqVO) {
        // 校验存在
        validateColumnSectionExists(updateReqVO.getId());
        // 更新
        CmsSectionDO updateObj = BeanUtils.toBean(updateReqVO, CmsSectionDO.class);
        cmsSectionMapper.updateById(updateObj);
        // 同步更新信息分配表中的小节名
        cmsContentMapper.updateSectionName(updateReqVO.getId(), updateReqVO.getName());

    }

    @Override
    public void deleteSection(Long id) {
        // 校验存在
        validateColumnSectionExists(id);
        // 校验是否有绑定的题目
        validateContentExists(id);
        // 删除
        cmsSectionMapper.deleteById(id);
    }


    private void validateColumnSectionExists(Long id) {
        if (cmsSectionMapper.selectById(id) == null) {
            throw exception(CMS_SECTION_NOT_EXISTS);
        }
    }

    private void validateContentExists(Long id){
        List<CmsQuestionAssignDO> objects = cmsQuestionAssignMapper.selectLists(null, null, null, id);
        if (CollUtil.isNotEmpty(objects)) {
            throw exception(CMS_SECTION_HAS_CONTENT);
        }
    }

    @Override
    public CmsSectionDO getColumnSection(Long id) {
        return cmsSectionMapper.selectById(id);
    }

    @Override
    public List<CmsSectionDO> getSectionList() {
        return cmsSectionMapper.selectListForTree();
    }

    @Override
    public List<AppCmsSectionRespVO> getMistakesSectionList(AppMistakeChapterReqVO reqVO) {
        return cmsSectionMapper.getMistakesSectionList(reqVO);
    }




}