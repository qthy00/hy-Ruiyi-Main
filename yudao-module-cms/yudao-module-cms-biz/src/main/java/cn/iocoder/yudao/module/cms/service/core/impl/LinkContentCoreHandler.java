package cn.iocoder.yudao.module.cms.service.core.impl;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.link.CmsLinkDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.link.CmsLinkGroupDO;
import cn.iocoder.yudao.module.cms.service.core.ICoreDataHandler;
import cn.iocoder.yudao.module.cms.service.link.CmsLinkGroupService;
import cn.iocoder.yudao.module.cms.service.link.CmsLinkService;
import cn.iocoder.yudao.module.cms.service.site.impl.SiteExportContext;
import cn.iocoder.yudao.module.cms.service.site.impl.SiteImportContext;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/25 06:04
 **/
@Slf4j
@Component
@RequiredArgsConstructor
public class LinkContentCoreHandler implements ICoreDataHandler {

    private final CmsLinkGroupService linkGroupService;

    private final CmsLinkService linkService;

    @Override
    public void onSiteExport(SiteExportContext context) {
        // cms_link_group
        AsyncTaskManager.setTaskTenPercentProgressInfo("正在导出友情链接数据");
        List<CmsLinkGroupDO> list = linkGroupService.getListBySiteId(context.getSite().getId());

        context.saveData(CmsLinkGroupDO.TABLE_NAME, JsonUtils.toJsonString(list));

        List<CmsLinkDO> linkList = linkService.getListBySiteId(context.getSite().getId());
        context.saveData(CmsLinkDO.TABLE_NAME, JsonUtils.toJsonString(linkList));
    }

    @Override
    public void onSiteImport(SiteImportContext context) {
        AsyncTaskManager.setTaskTenPercentProgressInfo("正在导入友情链接分组数据");
        // cms_link_group
        Map<Long, Long> linkGroupIdMap = new HashMap<>();
        List<File> files = context.readDataFiles(CmsLinkGroupDO.TABLE_NAME);
        files.forEach(f -> {
            List<CmsLinkGroupDO> list = JsonUtils.parseArray(f, CmsLinkGroupDO.class);
            for (CmsLinkGroupDO data : list) {
                Long oldLinkGroupId = data.getId();
                try {
                    data.setId(IdUtils.getSnowflakeId());
                    data.setSiteId(context.getSite().getId());
                    linkGroupService.createLinkGroup(data);
                    linkGroupIdMap.put(oldLinkGroupId, data.getId());
                } catch (Exception e) {
                    AsyncTaskManager.addErrMessage("导入友链分组数据`" + oldLinkGroupId + "`失败：" + e.getMessage());
                    log.error("Import friend link group failed: {}", data.getCode(), e);
                }
            }
        });
        // cms_link
        files = context.readDataFiles(CmsLinkDO.TABLE_NAME);
        files.forEach(f -> {
            List<CmsLinkDO> list = JsonUtils.parseArray(f, CmsLinkDO.class);
            for (CmsLinkDO data : list) {
                Long oldLinkId = data.getId();
                try {
                    data.setId(IdUtils.getSnowflakeId());
                    data.setSiteId(context.getSite().getId());
                    data.setGroupId(linkGroupIdMap.get(data.getGroupId()));
                    data.setLogo(context.dealInternalUrl(data.getLogo()));
                    linkService.createLink(data);
                } catch (Exception e) {
                    AsyncTaskManager.addErrMessage("导入友链数据`" + oldLinkId + "`失败：" + e.getMessage());
                    log.error("Import friend link failed: {}", data.getUrl(), e);
                }
            }
        });
    }
}
