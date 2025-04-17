package cn.iocoder.yudao.module.cms.service.pageWidget;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsPageWidgetDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.fixed.dict.PageWidgetStatus;
import cn.iocoder.yudao.module.cms.service.advertisement.CmsPageWidgetService;
import cn.iocoder.yudao.module.cms.service.publish.CmsPublishService;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.utils.SiteUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.BeanUtils;

import java.io.File;
import java.io.IOException;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/26 15:52
 **/
@Slf4j
@Data
public abstract class AbstractPageWidget implements IPageWidget{

    private CmsPageWidgetDO entity;

    private CmsPageWidgetService pageWidgetService;

    private CmsSiteService siteService;

    private CmsPublishService publishService;

    private String operator;

    @Override
    public CmsPageWidgetDO getPageWidgetEntity() {
        return this.entity;
    }

    @Override
    public void setPageWidgetEntity(CmsPageWidgetDO cmsPageWidget) {
        this.entity = cmsPageWidget;
    }

    @Override
    public String getOperator() {
        return operator;
    }

    @Override
    public void setOperator(String loginUser) {
        this.operator = loginUser;
    }

    @Override
    public void add() {
        CmsPageWidgetDO pageWidgetEntity = this.getPageWidgetEntity();
        pageWidgetEntity.setId(IdUtils.getSnowflakeId());
        pageWidgetEntity.setStatus(Integer.valueOf(PageWidgetStatus.DRAFT));
        this.getPageWidgetService().savePageWidget(pageWidgetEntity);
    }


    @Override
    public void save() {
        CmsPageWidgetDO pageWidgetEntity = this.getPageWidgetEntity();
        CmsPageWidgetDO dbPageWidget = this.getPageWidgetService().getPageWidget(this.getPageWidgetEntity().getId());
        BeanUtils.copyProperties(getPageWidgetEntity(), dbPageWidget);
        pageWidgetEntity.setStatus(Integer.valueOf(PageWidgetStatus.EDITING));
        this.getPageWidgetService().editPageWidget(pageWidgetEntity);
    }

    @Override
    public void delete() {
        this.getPageWidgetService().deletePageWidget(this.getPageWidgetEntity().getId());
        try {
            // 删除静态文件
            FileUtils.delete(new File(this.getStaticFilePath()));
        } catch (IOException e) {
            log.error("Delete file failed: {}", getStaticFilePath());
        }
    }

    @Override
    public void publish() {
        CmsPageWidgetDO pageWidgetEntity = this.getPageWidgetEntity();
        pageWidgetEntity.setStatus(Integer.valueOf(PageWidgetStatus.PUBLISHED));
        this.getPageWidgetService().editPageWidget(pageWidgetEntity);

        this.getPublishService().pageWidgetStaticize(this);
    }

    public String getStaticFilePath() {
        CmsPageWidgetDO widgetDO = this.getPageWidgetEntity();
        CmsSiteDO site = this.getSiteService().getSite(widgetDO.getSiteId());
        String siteRoot = SiteUtils.getSiteRoot(site, widgetDO.getPublishPipeCode());
        return siteRoot + widgetDO.getPath() + widgetDO.getId()
                + StrUtils.DOT + site.getStaticSuffix(widgetDO.getPublishPipeCode());
    }

    public CmsSiteService getSiteService() {
        if (this.siteService == null) {
            this.siteService = SpringUtils.getBean(CmsSiteService.class);
        }
        return siteService;
    }

    public CmsPageWidgetService getPageWidgetService() {
        if (this.pageWidgetService == null) {
            this.pageWidgetService = SpringUtils.getBean(CmsPageWidgetService.class);
        }
        return pageWidgetService;
    }

    public CmsPublishService getPublishService() {
        if (this.publishService == null) {
            this.publishService = SpringUtils.getBean(CmsPublishService.class);
        }
        return publishService;
    }


}
