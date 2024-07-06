package cn.iocoder.yudao.module.cms.service.chapter;

import cn.iocoder.yudao.module.cms.dal.dataobject.section.CmsSectionDO;
import cn.iocoder.yudao.module.cms.dal.mysql.section.CmsSectionMapper;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.cms.controller.admin.chapter.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.chapter.CmsChapterDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.chapter.CmsChapterMapper;

import java.util.List;
import java.util.Optional;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 章节 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsChapterServiceImpl implements CmsChapterService {

    @Resource
    private CmsChapterMapper cmsChapterMapper;

    @Resource
    private CmsSectionMapper cmsSectionMapper;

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
}