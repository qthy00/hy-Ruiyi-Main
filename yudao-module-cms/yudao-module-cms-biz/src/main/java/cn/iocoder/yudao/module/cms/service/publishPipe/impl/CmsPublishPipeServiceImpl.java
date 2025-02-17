package cn.iocoder.yudao.module.cms.service.publishPipe.impl;

import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import jakarta.validation.constraints.NotEmpty;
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

    @Resource
    private CmsSiteService siteService;

    @Override
    public Long createPublishPipe(CmsPublishPipeSaveReqVO createReqVO) {
        validateCodeUnique(createReqVO.getCode(), createReqVO.getSiteId(), createReqVO.getId());
        // 插入
        CmsPublishPipeDO publishPipe = BeanUtils.toBean(createReqVO, CmsPublishPipeDO.class);
        publishPipeMapper.insert(publishPipe);
        // 创建发布通道目录
        CmsSiteDO site = siteService.getSite(createReqVO.getSiteId());
        // 返回
        return publishPipe.getId();
    }



    @Override
    public void updatePublishPipe(CmsPublishPipeSaveReqVO updateReqVO) {
        // 校验存在
        validateCodeUnique(updateReqVO.getCode(), updateReqVO.getSiteId(), updateReqVO.getId());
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

    private void validateCodeUnique(String code, Long siteId, Long id) {
        if (publishPipeMapper.selectCount(new LambdaQueryWrapperX<CmsPublishPipeDO>()
                .eq(CmsPublishPipeDO::getCode, code)
                .eq(CmsPublishPipeDO::getSiteId, siteId)
                .eqIfPresent(CmsPublishPipeDO::getId, id)) > 0) {
            throw exception(PUBLISH_PIPE_CODE_EXISTS);
        }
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