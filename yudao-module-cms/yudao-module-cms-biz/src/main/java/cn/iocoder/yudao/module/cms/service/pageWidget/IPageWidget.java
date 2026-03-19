package cn.iocoder.yudao.module.cms.service.pageWidget;

import cn.iocoder.yudao.framework.security.core.LoginUser;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsPageWidgetDO;

/**
 * @author Lilia
 * @Description 页面部件
 * @date 2025/2/26 15:38
 **/
public interface IPageWidget {

    /**
     * 页面部件类型ID
     */
    default String getPageWidgetType() {
        return this.getPageWidgetEntity().getType();
    }

    /**
     * 页面部件基础数据实例
     */
    CmsPageWidgetDO getPageWidgetEntity();

    void setPageWidgetEntity(CmsPageWidgetDO cmsPageWidget);

    void add();

    void save();

    void delete();

    void publish();
    /**
     * 操作人
     *
     * @param loginUserId 操作人ID
     */
    void setOperator(String loginUserId);

    String getOperator();
}
