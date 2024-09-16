package cn.iocoder.yudao.module.cms.service.section;

import cn.iocoder.yudao.module.cms.controller.app.chapter.vo.AppMistakeChapterReqVO;
import cn.iocoder.yudao.module.cms.controller.app.section.vo.AppCmsSectionRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.chapter.CmsChapterDO;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.cms.controller.admin.section.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.section.CmsSectionDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.section.CmsSectionMapper;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.CMS_SECTION_NOT_EXISTS;

/**
 * 章节下的小节 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsSectionServiceImpl implements CmsSectionService {

    @Resource
    private CmsSectionMapper cmsSectionMapper;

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
    public void updateSection(CmsSectionSaveReqVO updateReqVO) {
        // 校验存在
        validateColumnSectionExists(updateReqVO.getId());
        // 更新
        CmsSectionDO updateObj = BeanUtils.toBean(updateReqVO, CmsSectionDO.class);
        cmsSectionMapper.updateById(updateObj);
    }

    @Override
    public void deleteSection(Long id) {
        // 校验存在
        validateColumnSectionExists(id);
        // 删除
        cmsSectionMapper.deleteById(id);
    }

    private void validateColumnSectionExists(Long id) {
        if (cmsSectionMapper.selectById(id) == null) {
            throw exception(CMS_SECTION_NOT_EXISTS);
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