package cn.iocoder.yudao.module.cms.service.internal.impl;

import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.column.impl.CatalogType_Link;
import cn.iocoder.yudao.module.cms.service.internal.IInternalDataType;
import cn.iocoder.yudao.module.cms.service.internal.InternalURL;
import cn.iocoder.yudao.module.cms.service.publish.CmsPublishService;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import freemarker.template.TemplateException;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Objects;

/**
 * @author Lilia
 * @Description 内部数据类型：栏目
 * @date 2025/2/26 20:28
 **/
@RequiredArgsConstructor
@Component(IInternalDataType.BEAN_NAME_PREFIX + InternalDataType_Catalog.ID)
public class InternalDataType_Catalog implements IInternalDataType {

    public final static String ID = "catalog";
    @Resource
    private CmsColumnService catalogService;
    @Resource
    private CmsPublishService publishService;

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getPageData(RequestData requestData) throws IOException, TemplateException{
        CmsColumnDO catalog = catalogService.getCatalog(requestData.getDataId());
        boolean listFlag = YesOrNo.isYes(Boolean.valueOf(requestData.getParams().get("list")));
        return publishService.getCatalogPageData(catalog, requestData, listFlag);
    }

    @Override
    public String getLink(InternalURL internalUrl, int pageIndex, String publishPipeCode, boolean isPreview) {
        CmsColumnDO catalog = catalogService.getCatalog(internalUrl.getId());
        return catalogService.getCatalogLink(catalog, pageIndex, publishPipeCode, isPreview);
    }

    @Override
    public boolean isLinkData(Long id) {
        CmsColumnDO catalog = catalogService.getCatalog(id);
        if (Objects.isNull(catalog)) {
            return false;
        }
        return CatalogType_Link.ID.equals(catalog.getCatalogType());
    }
}
