package cn.iocoder.yudao.module.cms.service.core.impl;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsAdvertisementDO;
import cn.iocoder.yudao.module.cms.service.advertisement.CmsAdvertisementService;
import cn.iocoder.yudao.module.cms.service.core.ICoreDataHandler;
import cn.iocoder.yudao.module.cms.service.site.impl.SiteExportContext;
import cn.iocoder.yudao.module.cms.service.site.impl.SiteImportContext;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.List;

/**
 * @author Lilia
 * @Description 广告页面部件内容核心数据处理器
 * @date 2025/3/14 01:02
 **/
@Slf4j
@Component
@RequiredArgsConstructor
public class AdCoreDataHandler implements ICoreDataHandler {

    private final CmsAdvertisementService advertisementService;

    @Override
    public void onSiteExport(SiteExportContext context) {
        // cms_advertisement
        AsyncTaskManager.setTaskTenPercentProgressInfo("正在导出广告数据");
        List<CmsAdvertisementDO> list = advertisementService.selectListBySiteId(context.getSite().getId());
        context.saveData(CmsAdvertisementDO.TABLE_NAME, JsonUtils.toJsonString(list));
    }

    @Override
    public void onSiteImport(SiteImportContext context) {
        AsyncTaskManager.setTaskTenPercentProgressInfo("正在导入广告数据");
        List<File> files = context.readDataFiles(CmsAdvertisementDO.TABLE_NAME);
        files.forEach(f -> {
            List<CmsAdvertisementDO> list = JsonUtils.parseArray(f, CmsAdvertisementDO.class);
            for (CmsAdvertisementDO data : list) {
                Long oldAdvertisementId = data.getId();
                try {
                    data.setId(IdUtils.getSnowflakeId());
                    data.setSiteId(context.getSite().getId());
                    data.setAdSpaceId(context.getPageWidgetIdMap().get(data.getAdSpaceId()));
                    data.setResourcePath(context.dealInternalUrl(data.getResourcePath()));
                    data.setRedirectUrl(context.dealInternalUrl(data.getRedirectUrl()));
                    data.setCreator(context.getOperator());
                    advertisementService.createAdvertisement(data);
                } catch (Exception e) {
                    AsyncTaskManager.addErrMessage("导入广告数据`" + oldAdvertisementId + "`失败：" + e.getMessage());
                    log.error("Import advertisement failed: {}", data.getId(), e);
                }
            }
        });
    }
}
