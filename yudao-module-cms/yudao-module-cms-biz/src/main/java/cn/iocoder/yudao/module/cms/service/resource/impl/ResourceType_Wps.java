package cn.iocoder.yudao.module.cms.service.resource.impl;

import cn.iocoder.yudao.module.cms.dal.dataobject.resource.CmsResourceDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.mysql.resource.CmsResourceMapper;
import cn.iocoder.yudao.module.cms.service.resource.IResourceType;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.utils.ResourceUtils;
import cn.iocoder.yudao.module.infra.service.file.FileService;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/16 15:01
 **/
@RequiredArgsConstructor
@Component(IResourceType.BEAN_NAME_PREFIX + ResourceType_Wps.ID)
public class ResourceType_Wps implements IResourceType {

    public final static String ID = "wps";

    public static final String NAME = "办公文档";

    private final static String[] SuffixArray = {"docx", "doc",
            "xlsx", "xls", "csv",
            "pptx", "ppt",
            "pdf",
            "wps", "md", "txt", "rtf",
            "docm", "xlsm", "vsd", "rtf", "odt", "wmf", "emf", "dps",
            "et", "ods", "ots", "tsv", "odp", "otp", "sxi", "ott",
            "vsdx", "fodt", "fods", "xltx", "tga", "psd", "dotm",
            "ett", "xlt", "xltm", "wpt", "dot", "xlam", "dotx", "xla", "pages", "eps"};

    private final CmsSiteService siteService;

    private final CmsResourceMapper resourceMapper;

    private final AsyncTaskManager asyncTaskManager;

    private final FileService fileService;

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public String[] getUsableSuffix() {
        return SuffixArray;
    }

    @Override
    public void asyncProcess(CmsResourceDO resource) {
        asyncTaskManager.execute(() -> processResource(resource));
    }

    @Override
    public CmsResourceDO syncProcess(CmsResourceDO resource) {
        return processResource(resource); // 无异步包装，直接同步执行
    }

    private CmsResourceDO processResource(CmsResourceDO resource) {
        Long siteId = resource.getSiteId();
        CmsSiteDO site = siteService.getSite(siteId);
        String resourcePath = ResourceUtils.resolveStoragePath(resource.getPath(), resource.getConfigId());


        // 3. 获取页数和生成封面
        int pages = 0;
        String coverImagePath = null;


        return resource;
    }

}
