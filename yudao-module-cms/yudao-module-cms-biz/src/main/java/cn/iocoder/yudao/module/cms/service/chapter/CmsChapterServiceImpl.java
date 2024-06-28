package cn.iocoder.yudao.module.cms.service.chapter;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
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
        validateColumnChapterExists(updateReqVO.getId());
        // 更新
        CmsChapterDO updateObj = BeanUtils.toBean(updateReqVO, CmsChapterDO.class);
        cmsChapterMapper.updateById(updateObj);
    }

    @Override
    public void deleteColumnChapter(Long id) {
        // 校验存在
        validateColumnChapterExists(id);
        // 删除
        cmsChapterMapper.deleteById(id);
    }

    private void validateColumnChapterExists(Long id) {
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
        return cmsChapterMapper.selectList();
    }
}