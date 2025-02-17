package cn.iocoder.yudao.module.cms.service.resource.impl;

import cn.iocoder.yudao.module.cms.service.resource.CmsResourceService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.cms.controller.admin.resource.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.resource.CmsResourceDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.resource.CmsResourceMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * CMS资源 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsResourceServiceImpl implements CmsResourceService {

    @Resource
    private CmsResourceMapper resourceMapper;

    @Override
    public Long createResource(CmsResourceSaveReqVO createReqVO) {
        // 插入
        CmsResourceDO resource = BeanUtils.toBean(createReqVO, CmsResourceDO.class);
        resourceMapper.insert(resource);
        // 返回
        return resource.getId();
    }

    @Override
    public void updateResource(CmsResourceSaveReqVO updateReqVO) {
        // 校验存在
        validateResourceExists(updateReqVO.getId());
        // 更新
        CmsResourceDO updateObj = BeanUtils.toBean(updateReqVO, CmsResourceDO.class);
        resourceMapper.updateById(updateObj);
    }

    @Override
    public void deleteResource(Long id) {
        // 校验存在
        validateResourceExists(id);
        // 删除
        resourceMapper.deleteById(id);
    }

    private void validateResourceExists(Long id) {
        if (resourceMapper.selectById(id) == null) {
            throw exception(RESOURCE_NOT_EXISTS);
        }
    }

    @Override
    public CmsResourceDO getResource(Long id) {
        return resourceMapper.selectById(id);
    }

    @Override
    public PageResult<CmsResourceDO> getResourcePage(CmsResourcePageReqVO pageReqVO) {
        return resourceMapper.selectPage(pageReqVO);
    }

}