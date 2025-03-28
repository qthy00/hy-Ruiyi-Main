package cn.iocoder.yudao.module.cms.service.site;

import java.util.*;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.site.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 网站管理 Service 接口
 *
 * @author 叶福东
 */
public interface CmsSiteService {

    /**
     * 创建网站管理
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createSite(@Valid CmsSiteSaveReqVO createReqVO);

    /**
     * 更新网站管理
     *
     * @param updateReqVO 更新信息
     */
    void updateSite(@Valid CmsSiteSaveReqVO updateReqVO);

    /**
     * 删除网站管理
     *
     * @param id 编号
     */
    void deleteSite(Long id);

    /**
     * 获得网站管理
     *
     * @param id 编号
     * @return 网站管理
     */
    CmsSiteDO getSite(Long id);

    /**
     * 获得网站管理分页
     *
     * @param pageReqVO 分页查询
     * @return 网站管理分页
     */
    PageResult<CmsSiteDO> getSitePage(CmsSitePageReqVO pageReqVO);

    /**
     * 获取当前站点，保存在token中
     */
    CmsSiteDO getCurrentSite(Long siteId);

    void updateById(CmsSiteDO site);
    /**
     * 保存站点扩展配置
     *
     * @param siteId 站点ID
     * @param configs 扩展配置
     */
    void updateSiteExtend(Long siteId, Map<String, String> configs);

    PageResult<CmsSiteDO> getPageByQuery(PageParam pageParam, LambdaQueryWrapper<CmsSiteDO> query);
    /**
     * 保存站点默认模板配置
     *
     * @param reqVO
     * @return
     */
    void saveSiteDefaultTemplate(SiteDefaultTemplateDTO reqVO);

    List<CmsSiteDO> getSiteList();

    void clearCache(Long id);
}