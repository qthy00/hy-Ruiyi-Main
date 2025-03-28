package cn.iocoder.yudao.module.cms.service.pageWidget;

import cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo.CmsPageWidgetRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo.CmsPageWidgetSaveReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsPageWidgetDO;

/**
 * @author Lilia
 * @Description 页面部件类型
 * @date 2025/2/26 15:38
 **/
public interface IPageWidgetType {
    /**
     * Bean名称前缀
     */
    String BEAN_NAME_PREFIX = "PageWidgetType_";

    /**
     * 唯一标识：类型Id
     */
    String getId();

    /**
     * 类型名
     */
    String getName();

    /**
     * 类型图标
     */
    String getIcon();

    /**
     * 获取路由地址
     */
    String getRoute();

    /**
     * 加载部件数据详情
     *
     * @param pageWidget
     * @return
     */
    IPageWidget loadPageWidget(CmsPageWidgetDO pageWidget);


    default Class<?> getAddDTOClass() {
        return CmsPageWidgetSaveReqVO.class;
    }

    default Class<?> getEditDTOClass() {
        return CmsPageWidgetSaveReqVO.class;
    }

    /**
     * 页面部件数据转VO
     *
     * @param pageWidget
     * @return
     */
    CmsPageWidgetRespVO getPageWidgetVO(CmsPageWidgetDO pageWidget);

    /**
     * 创建页面部件实例
     *
     * @return
     */
    IPageWidget newInstance();

    /**
     * 获取模板页面部件内容
     *
     * @param pageWidget
     * @param isPreview
     * @return
     */
    Object parseContent(CmsPageWidgetDO pageWidget, String publishPipeCode, boolean isPreview);
}
