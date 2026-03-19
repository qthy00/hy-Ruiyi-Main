package cn.iocoder.yudao.module.cms.service.internal.impl;

import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.internal.IInternalDataType;
import cn.iocoder.yudao.module.cms.service.internal.InternalURL;
import cn.iocoder.yudao.module.cms.service.publish.CmsPublishService;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.utils.SiteUtils;
import freemarker.template.TemplateException;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/17 23:57
 **/
@RequiredArgsConstructor
@Component(IInternalDataType.BEAN_NAME_PREFIX + InternalDataType_Site.ID)
public class InternalDataType_Site implements IInternalDataType {

    public final static String ID = "site";

    private final CmsSiteService siteService;

    private final CmsPublishService publishService;

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getPageData(RequestData requestData) throws IOException, TemplateException {
        CmsSiteDO site = siteService.getSite(requestData.getDataId());
        return this.publishService.getSitePageData(site, requestData);
    }

    @Override
    public String getLink(InternalURL internalUrl, int pageIndex, String publishPipeCode, boolean isPreview) {
        CmsSiteDO site = siteService.getSite(internalUrl.getId());
        return SiteUtils.getSiteLink(site, publishPipeCode, isPreview);
    }
}
