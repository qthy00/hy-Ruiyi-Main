package cn.iocoder.yudao.module.cms.service.advertisement;

import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.security.core.LoginUser;
import cn.iocoder.yudao.module.cms.service.pageWidget.IPageWidget;
import cn.iocoder.yudao.module.cms.service.pageWidget.IPageWidgetType;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsPageWidgetDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

import java.util.List;

/**
 * 页面部件 Service 接口
 *
 * @author Lilia
 */
public interface CmsPageWidgetService {

    /**
     * 获取页面部件类型列表
     */
    List<IPageWidgetType> getPageWidgetTypes();

    /**
     * 创建页面部件
     *
     */
    void savePageWidget(CmsPageWidgetDO pageWidgetEntity);
    void createPageWidget(IPageWidget pw);
    /**
     * 更新页面部件
     *
     */
    void editPageWidget(CmsPageWidgetDO pageWidgetEntity);
    void updatePageWidgetBatch(List<CmsPageWidgetDO> pageWidgets);
    void updatePageWidget(IPageWidget pw);

    void deletePageWidget(Long id);

    /**
     * 删除页面部件
     *
     * @param pageWidgetIds 编号
     * @param operator 操作人
     */
    void deletePageWidget(List<Long> pageWidgetIds, String operator);

    /**
     * 获得页面部件
     *
     * @param id 编号
     * @return 页面部件
     */
    CmsPageWidgetDO getPageWidget(Long id);

    /**
     * 获取页面部件缓存数据
     *
     * @param code
     * @return
     */
    CmsPageWidgetDO getPageWidget(Long siteId, String code);

    /**
     * 获得页面部件分页
     *
     * @param pageReqVO 分页查询
     * @return 页面部件分页
     */
    PageResult<CmsPageWidgetDO> getPageWidgetPage(CmsPageWidgetPageReqVO pageReqVO);

    /**
     * 获取指定页面部件类型
     */
    IPageWidgetType getPageWidgetType(String type);

    CmsPageWidgetDO getOne(CmsPageWidgetPageReqVO cmsPageWidgetPageReqVO);
    /**
     * 删除栏目相关页面部件数据
     *
     * @param ancestors
     */
    void deletePageWidgetsByCatalog(String ancestors);
    void deletePageWidgetBySiteId(Long siteId);


    List<CmsPageWidgetDO> selectListByQuery(LambdaQueryWrapperX<CmsPageWidgetDO> query);


    void publishPageWidgets(List<Long> pageWidgetId, String operator);


}