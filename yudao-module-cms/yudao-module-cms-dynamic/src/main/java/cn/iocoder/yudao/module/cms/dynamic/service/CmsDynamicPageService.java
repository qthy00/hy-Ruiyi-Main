package cn.iocoder.yudao.module.cms.dynamic.service;

import java.io.IOException;
import java.util.*;

import cn.iocoder.yudao.module.cms.dynamic.controller.admin.vo.CmsDynamicPagePageReqVO;
import cn.iocoder.yudao.module.cms.dynamic.controller.admin.vo.CmsDynamicPageSaveReqVO;
import cn.iocoder.yudao.module.cms.dynamic.dal.dataobject.CmsDynamicPageDO;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;

/**
 * 动态页面 Service 接口
 *
 * @author Lilia
 */
public interface CmsDynamicPageService {

    String DYNAMIC_PATH_PREFIX = "dynamic/page/";

    /**
     * 创建动态页面
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createDynamicPage(@Valid CmsDynamicPageSaveReqVO createReqVO);
    void createDynamicPage(CmsDynamicPageDO createReqVO);
    /**
     * 更新动态页面
     *
     * @param updateReqVO 更新信息
     */
    void updateDynamicPage(@Valid CmsDynamicPageSaveReqVO updateReqVO);

    /**
     * 删除动态页面
     *
     * @param ids 编号
     */
    void deleteDynamicPage(List<Long> ids);

    /**
     * 获得动态页面
     *
     * @param id 编号
     * @return 动态页面
     */
    CmsDynamicPageDO getDynamicPage(Long id);

    /**
     * 获得动态页面分页
     *
     * @param pageReqVO 分页查询
     * @return 动态页面分页
     */
    PageResult<CmsDynamicPageDO> getDynamicPagePage(CmsDynamicPagePageReqVO pageReqVO);

    void generateDynamicPage(String requestURI, Long siteId, String publishPipeCode, Boolean preview,
                             Map<String, String> parameters, HttpServletResponse response)
            throws IOException;

    void beforeSiteDelete(Long siteId);

    List<CmsDynamicPageDO> selectListBySiteId(Long siteId);

    Long selectCountByPath(String path);

}