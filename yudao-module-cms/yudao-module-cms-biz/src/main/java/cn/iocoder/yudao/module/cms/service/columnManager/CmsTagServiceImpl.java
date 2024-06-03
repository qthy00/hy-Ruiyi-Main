package cn.iocoder.yudao.module.cms.service.columnManager;

import cn.iocoder.yudao.module.cms.dal.dataobject.columnManager.CmsColumnTagDO;
import cn.iocoder.yudao.module.cms.dal.mysql.columnManager.CmsColumnTagMapper;
import cn.iocoder.yudao.module.cms.utils.StringFunc;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.cms.controller.admin.columnManager.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.columnManager.CmsTagDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.columnManager.CmsTagMapper;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 科目 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsTagServiceImpl implements CmsTagService {

    @Resource
    private CmsTagMapper cmsTagMapper;

    @Resource
    private CmsColumnTagMapper cmsColumnTagMapper;

    @Override
    public Long createTags(CmsTagSaveReqVO createReqVO) {
        String tagName = createReqVO.getName();
        // 检查是否存在同名内容
        LambdaQueryWrapper<CmsTagDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CmsTagDO::getName, tagName);
        CmsTagDO existingTag = cmsTagMapper.selectOne(queryWrapper);
        if (existingTag != null) {
            CmsColumnTagDO columnTags = cmsColumnTagMapper.selectOne(createReqVO.getColumnId(),existingTag.getId());
            if(columnTags == null){
                //添加标签与栏目的关联
                cmsColumnTagMapper.createColumnTag(existingTag.getId(), createReqVO.getColumnId());
            }
            return existingTag.getId();
        } else {
            // 不存在同名内容，插入新数据
            CmsTagDO createObj = BeanUtils.toBean(createReqVO, CmsTagDO.class);
            cmsTagMapper.insert(createObj);
            //添加标签与栏目的关联
            cmsColumnTagMapper.createColumnTag(createObj.getId(), createReqVO.getColumnId());
            return createObj.getId();
        }
    }


    @Override
    public void updateTags(CmsTagSaveReqVO updateReqVO) {
        // 校验存在
        validateTagsExists(updateReqVO.getId());
        // 更新
        CmsTagDO updateObj = BeanUtils.toBean(updateReqVO, CmsTagDO.class);
        cmsTagMapper.updateById(updateObj);
    }

    @Override
    public void deleteTags(Long id) {
        // 校验存在
        validateTagsExists(id);
        // 删除
        cmsTagMapper.deleteById(id);
    }

    private void validateTagsExists(Long id) {
        if (cmsTagMapper.selectById(id) == null) {
            throw exception(INFO_EXAM_SUBJECT_NOT_EXISTS);
        }
    }

    @Override
    public CmsTagDO getTags(Long id) {
        return cmsTagMapper.selectById(id);
    }

    @Override
    public PageResult<CmsTagDO> getTagsPage(CmsTagPageReqVO pageReqVO) {
        return cmsTagMapper.selectPage(pageReqVO);
    }


    @Override
    public List<CmsTagDO> getTagsById(Long columnId) {
        return cmsTagMapper.getTagsById(columnId);
    }

}