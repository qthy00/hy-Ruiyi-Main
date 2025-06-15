package cn.iocoder.yudao.module.cms.service.publish;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.PublishContentReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsPageWidgetDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import cn.iocoder.yudao.module.system.async.AsyncTask;
import cn.iocoder.yudao.module.cms.service.content.IContent;
import cn.iocoder.yudao.module.cms.service.internal.IInternalDataType;
import cn.iocoder.yudao.module.cms.service.pageWidget.IPageWidget;
import freemarker.template.TemplateException;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;

import java.io.IOException;
import java.util.List;
import java.util.Set;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/17 23:58
 **/
public interface CmsPublishService {

    /**
     * 发布站点首页
     *
     * 此方法供API发布站点首页调用，做基础校验
     *
     * @param site
     * @return
     * @throws IOException
     * @throws TemplateException
     */
    void publishSiteIndex(CmsSiteDO site) throws IOException, TemplateException;

    /**
     * 发布全站，异步任务
     * <p>
     * 发布站点下所有栏目及指定状态内容
     *
     * @param site
     * @param contentStatus
     * @return
     */
    AsyncTask publishAll(CmsSiteDO site, final String contentStatus);

    /**
     * 站点首页页面内容
     *
     * @param site
     * @param requestData
     * @return
     * @throws IOException
     * @throws TemplateException
     */
    String getSitePageData(CmsSiteDO site, IInternalDataType.RequestData requestData)
            throws IOException, TemplateException;

    /**
     * 获取栏目模板页面内容
     *
     * @param catalog
     * @param requestData
     * @param listFlag
     * @return
     * @throws IOException
     * @throws TemplateException
     */
    String getCatalogPageData(CmsColumnDO catalog, IInternalDataType.RequestData requestData, boolean listFlag) throws IOException, TemplateException;


    /**
     * 发布栏目，异步任务
     *
     * @param CatalogIds 栏目ID
     * @param publishChild  是否发布子栏目
     * @param publishDetail 是否发布详情页
     * @param publishStatus 指定发布内容状态
     * @return
     */
    AsyncTask publishCatalog(Set<Long> CatalogIds, boolean publishChild, boolean publishDetail,
                             String publishStatus);

    /**
     * 获取内容模板页面结果
     *
     * @param content
     * @param requestData
     * @return
     * @throws IOException
     * @throws TemplateException
     */
    String getContentPageData(CmsContentDO content, IInternalDataType.RequestData requestData)
            throws IOException, TemplateException;

    /**
     * 发布内容，创建异步任务发布
     *
     * @param content
     */
    void asyncPublishContent(IContent<?> content);

    /**
     * 发布内容
     *
     * @param contentIds
     * @param types
     * @param status
     * @return
     * @throws IOException
     * @throws TemplateException
     */
    AsyncTask publishContent(Long siteId, List<Long> contentIds, List<String> types, String status) ;

    /**
     * 获取内容扩展模板解析内容
     *
     * @param content
     * @param publishPipeCode
     * @param isPreview
     * @return
     * @throws IOException
     * @throws TemplateException
     */
    String getContentExPageData(CmsContentDO content, String publishPipeCode, boolean isPreview)
            throws IOException, TemplateException;

    /**
     * 获取页面部件模板解析内容
     *
     * @param pageWidget
     * @param isPreview
     * @return
     * @throws IOException
     * @throws TemplateException
     */
    String getPageWidgetPageData(CmsPageWidgetDO pageWidget, boolean isPreview) throws IOException, TemplateException;


    /**
     * 页面部件静态化
     *
     * @param pageWidget
     */
    void pageWidgetStaticize(IPageWidget pageWidget);

}
