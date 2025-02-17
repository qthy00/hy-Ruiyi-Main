package cn.iocoder.yudao.module.cms.service.publishPipe.impl;

import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.cms.controller.admin.publishPipe.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.publishPipe.CmsPublishPipeDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.publishPipe.CmsPublishPipeMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 发布通道 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsPublishPipeServiceImpl implements CmsPublishPipeService {

    @Resource
    private CmsPublishPipeMapper publishPipeMapper;

    @Override
    public Long createPublishPipe(CmsPublishPipeSaveReqVO createReqVO) {
        // 插入
        CmsPublishPipeDO publishPipe = BeanUtils.toBean(createReqVO, CmsPublishPipeDO.class);
        publishPipeMapper.insert(publishPipe);
        // 返回
        return publishPipe.getId();
    }

    @Override
    public void updatePublishPipe(CmsPublishPipeSaveReqVO updateReqVO) {
        // 校验存在
        validatePublishPipeExists(updateReqVO.getId());
        // 更新
        CmsPublishPipeDO updateObj = BeanUtils.toBean(updateReqVO, CmsPublishPipeDO.class);
        publishPipeMapper.updateById(updateObj);
    }

    @Override
    public void deletePublishPipe(Long id) {
        // 校验存在
        validatePublishPipeExists(id);
        // 删除
        publishPipeMapper.deleteById(id);
    }

    private void validatePublishPipeExists(Long id) {
        if (publishPipeMapper.selectById(id) == null) {
            throw exception(PUBLISH_PIPE_NOT_EXISTS);
        }
    }

    @Override
    public CmsPublishPipeDO getPublishPipe(Long id) {
        return publishPipeMapper.selectById(id);
    }

    @Override
    public PageResult<CmsPublishPipeDO> getPublishPipePage(CmsPublishPipePageReqVO pageReqVO) {
        return publishPipeMapper.selectPage(pageReqVO);
    }

}