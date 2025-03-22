package cn.iocoder.yudao.module.cms.service.siteProperty;

import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.cms.controller.admin.siteProperty.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.siteProperty.CmsSitePropertyDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.siteProperty.CmsSitePropertyMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 站点自定义属性 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsSitePropertyServiceImpl implements CmsSitePropertyService {

    @Resource
    private CmsSitePropertyMapper sitePropertyMapper;

    @Override
    public Long createSiteProperty(CmsSitePropertySaveReqVO createReqVO) {
        // 插入
        CmsSitePropertyDO siteProperty = BeanUtils.toBean(createReqVO, CmsSitePropertyDO.class);
        sitePropertyMapper.insert(siteProperty);
        // 返回
        return siteProperty.getId();
    }

    @Override
    public void createSiteProperty(CmsSitePropertyDO createReqVO) {
        sitePropertyMapper.insert(createReqVO);
    }

    @Override
    public void updateSiteProperty(CmsSitePropertySaveReqVO updateReqVO) {
        // 校验存在
        validateSitePropertyExists(updateReqVO.getId());
        // 更新
        CmsSitePropertyDO updateObj = BeanUtils.toBean(updateReqVO, CmsSitePropertyDO.class);
        sitePropertyMapper.updateById(updateObj);
    }

    @Override
    public void deleteSiteProperty(Long id) {
        // 校验存在
        validateSitePropertyExists(id);
        // 删除
        sitePropertyMapper.deleteById(id);
    }

    private void validateSitePropertyExists(Long id) {
        if (sitePropertyMapper.selectById(id) == null) {
            throw exception(SITE_PROPERTY_NOT_EXISTS);
        }
    }

    @Override
    public CmsSitePropertyDO getSiteProperty(Long id) {
        return sitePropertyMapper.selectById(id);
    }

    @Override
    public PageResult<CmsSitePropertyDO> getSitePropertyPage(CmsSitePropertyPageReqVO pageReqVO) {
        return sitePropertyMapper.selectPage(pageReqVO);
    }

    @Override
    public PageResult<CmsSitePropertyDO> getPageByQuery(PageParam pageParam, LambdaQueryWrapperX<CmsSitePropertyDO> query) {
        return sitePropertyMapper.selectPage(pageParam, query);
    }

    @Override
    public List<CmsSitePropertyDO> selectListBySiteId(Long siteId) {
        return sitePropertyMapper.selectList(CmsSitePropertyDO::getSiteId,siteId);
    }

    @Override
    public Long selectCountBySiteId(Long siteId) {
        return sitePropertyMapper.selectCount(CmsSitePropertyDO::getSiteId,siteId);
    }

    @Override
    public void deleteByQuery(LambdaQueryWrapper<CmsSitePropertyDO> query) {
        sitePropertyMapper.delete(query);
    }

}