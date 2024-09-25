package cn.iocoder.yudao.module.cms.service.site;

import cn.hutool.core.lang.Assert;
import cn.iocoder.yudao.framework.security.core.LoginUser;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.cms.controller.admin.site.vo.*;
import cn.iocoder.yudao.module.cms.CmsConstants;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.site.CmsSiteMapper;

import java.util.Objects;
import java.util.Optional;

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
    public CmsSiteDO getCurrentSite(HttpServletRequest request) {
        CmsSiteDO site = null;
        //从请求头中获取站点ID
        String siteId = request.getHeader(CmsConstants.HEADER_CURRENT_SITE);
        if (StringUtils.hasText(siteId)) {
            try {
                site = this.getSite(Long.valueOf(siteId));
            } catch (Exception ignored) {

            }
        }
        // 无当前站点或当前站点无权限则取数据库查找一条有权限的站点数据作为当前站点
        if (Objects.isNull(site)) {
            site = siteMapper.selectOne(new LambdaQueryWrapper<CmsSiteDO>().last("limit 1"));
        }
        Assert.notNull(site, "无站点数据");
        return site;
    }
}