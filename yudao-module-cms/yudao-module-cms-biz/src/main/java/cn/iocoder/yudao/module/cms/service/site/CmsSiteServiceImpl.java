package cn.iocoder.yudao.module.cms.service.site;

import cn.hutool.core.lang.Assert;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.servlet.http.HttpServletRequest;
import org.checkerframework.checker.units.qual.N;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.cms.controller.admin.site.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.site.CmsSiteMapper;

import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 网站管理 Service 实现类
 *
 * @author 叶福东
 */
@Service
@Validated
public class CmsSiteServiceImpl implements CmsSiteService {

    @Resource
    private CmsSiteMapper siteMapper;

    @Override
    public Long createSite(CmsSiteSaveReqVO createReqVO) {
        // 插入
        CmsSiteDO site = BeanUtils.toBean(createReqVO, CmsSiteDO.class);
        siteMapper.insert(site);
        // 返回
        return site.getId();
    }

    @Override
    public void updateSite(CmsSiteSaveReqVO updateReqVO) {
        // 校验存在
        validateSiteExists(updateReqVO.getId());
        // 更新
        CmsSiteDO updateObj = BeanUtils.toBean(updateReqVO, CmsSiteDO.class);
        siteMapper.updateById(updateObj);
    }

    @Override
    public void deleteSite(Long id) {
        // 校验存在
        validateSiteExists(id);
        // 删除
        siteMapper.deleteById(id);
    }

    private void validateSiteExists(Long id) {
        if (siteMapper.selectById(id) == null) {
            throw exception(SITE_NOT_EXISTS);
        }
    }

    @Override
    public CmsSiteDO getSite(Long id) {
        return siteMapper.selectById(id);
    }

    @Override
    public PageResult<CmsSiteDO> getSitePage(CmsSitePageReqVO pageReqVO) {
        return siteMapper.selectPage(pageReqVO);
    }

    @Override
    public CmsSiteDO getCurrentSite(Long siteId) {
        CmsSiteDO site = getSite(siteId);
        // 无当前站点或当前站点无权限则取数据库查找一条有权限的站点数据作为当前站点
        if (Objects.isNull(site)) {
            site = siteMapper.selectOne(new LambdaQueryWrapper<CmsSiteDO>().last("limit 1"));
        }
        if(Objects.isNull(site)){
            throw exception(SITE_NOT_EXISTS);
        }
        return site;
    }

    @Override
    public void updateById(CmsSiteDO site) {
        siteMapper.updateById(site);
    }
}