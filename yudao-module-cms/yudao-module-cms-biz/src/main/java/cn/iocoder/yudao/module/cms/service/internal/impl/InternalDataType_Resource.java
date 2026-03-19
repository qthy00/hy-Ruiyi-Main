package cn.iocoder.yudao.module.cms.service.internal.impl;

import cn.iocoder.yudao.module.cms.dal.dataobject.resource.CmsResourceDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.internal.IInternalDataType;
import cn.iocoder.yudao.module.cms.service.internal.InternalURL;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.utils.ResourceUtils;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description 内部数据类型：资源
 * @date 2025/2/28 00:06
 **/
@RequiredArgsConstructor
@Component(IInternalDataType.BEAN_NAME_PREFIX + InternalDataType_Resource.ID)
public class InternalDataType_Resource implements IInternalDataType {

    public final static String ID = "resource";

    public static final String InternalUrl_Param_SiteId = "sid"; // 内部链接参数：站点ID

    public static final String InternalUrl_Param_StorageType = "st"; // 内部链接参数：存储方式

    @Resource
    private CmsSiteService siteService;

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getLink(InternalURL internalUrl, int pageIndex, String publishPipeCode, boolean isPreview) {
        long siteId = MapUtils.getLongValue(internalUrl.getParams(), InternalUrl_Param_SiteId);
        CmsSiteDO site = siteService.getSite(siteId);
        String storageType = MapUtils.getString(internalUrl.getParams(), InternalUrl_Param_StorageType, "Local");

        String prefix = ResourceUtils.getResourcePrefix(storageType, site, publishPipeCode, isPreview);
        return prefix + internalUrl.getPath();
    }

    /**
     * 资源文件内部链接比较特殊，很多地方使用，路径不会变化且不缓存，不适合每次解析都从数据库读取资源信息，
     * 因此直接将路径放到内部链接上，后续解析仅需添加上站点资源地址前缀即可。
     *
     * @param resource 资源数据
     */
    public static String getInternalUrl(CmsResourceDO resource) {
        InternalURL internalURL = new InternalURL(ID, resource.getId(), resource.getPath());
        internalURL.addParam(InternalUrl_Param_SiteId, resource.getSiteId().toString());
        internalURL.addParam(InternalUrl_Param_StorageType, resource.getStorageType());
        return internalURL.toIUrl();
    }
}
