package cn.iocoder.yudao.module.cms.service.pageWidget;

import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsPageWidgetDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.fixed.PageWidgetStatus;
import cn.iocoder.yudao.module.cms.service.advertisement.CmsPageWidgetService;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.publish.CmsPublishService;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.utils.SiteUtils;
import jakarta.annotation.Resource;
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

    @Resource
    private CmsPageWidgetService pageWidgetService;
    @Resource
    private CmsSiteService siteService;
    @Resource
    private CmsColumnService catalogService;
    @Resource
    private CmsPublishService publishService;

    @Override
    public CmsPageWidgetDO getPageWidgetEntity() {
        return this.entity;
    }

    @Override
    public void setPageWidgetEntity(CmsPageWidgetDO cmsPageWidget) {
        this.entity = cmsPageWidget;
    }


    @Override
    public void add() {
        CmsPageWidgetDO pageWidgetEntity = getPageWidgetEntity();
        pageWidgetEntity.setStatus(Integer.valueOf(PageWidgetStatus.DRAFT));
        pageWidgetService.savePageWidget(pageWidgetEntity);
    }


    @Override
    public void save() {
        CmsPageWidgetDO pageWidgetEntity = getPageWidgetEntity();
        CmsPageWidgetDO dbPageWidget = pageWidgetService.getPageWidget(getPageWidgetEntity().getId());
        BeanUtils.copyProperties(getPageWidgetEntity(), dbPageWidget);
        pageWidgetEntity.setStatus(Integer.valueOf(PageWidgetStatus.EDITING));
        this.getPageWidgetService().editPageWidget(pageWidgetEntity);
    }

    @Override
    public void delete() {
        pageWidgetService.deletePageWidget(getPageWidgetEntity().getId());
        try {
            // 删除静态文件
            FileUtils.delete(new File(getStaticFilePath()));
        } catch (IOException e) {
            log.error("Delete file failed: {}", getStaticFilePath());
        }
    }

    @Override
    public void publish() {
        CmsPageWidgetDO pageWidgetEntity = this.getPageWidgetEntity();
        pageWidgetEntity.setStatus(Integer.valueOf(PageWidgetStatus.PUBLISHED));
        pageWidgetService.editPageWidget(pageWidgetEntity);
        publishService.pageWidgetStaticize(this);
    }

    public String getStaticFilePath() {
        CmsPageWidgetDO widgetDO = getPageWidgetEntity();
        CmsSiteDO site = siteService.getSite(widgetDO.getSiteId());
        String siteRoot = SiteUtils.getSiteRoot(site, widgetDO.getPublishPipeCode());
        return siteRoot + widgetDO.getPath() + widgetDO.getId()
                + StrUtils.DOT + site.getStaticSuffix(widgetDO.getPublishPipeCode());
    }

}
