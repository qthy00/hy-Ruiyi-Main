package cn.iocoder.yudao.module.cms.service.core.impl;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.dynamicPage.CmsDynamicPageDO;
import cn.iocoder.yudao.module.cms.service.core.ICoreDataHandler;
import cn.iocoder.yudao.module.cms.service.dynamicPage.CmsDynamicPageService;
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
 * @Description 自定义动态模板核心数据处理器
 * @date 2025/3/14 16:34
 **/
@Slf4j
@Component
@RequiredArgsConstructor
public class DynamicCoreHandler implements ICoreDataHandler {

    private final CmsDynamicPageService dynamicPageService;

    @Override
    public void onSiteExport(SiteExportContext context) {
        // cms_dynamic_page
        AsyncTaskManager.setTaskTenPercentProgressInfo("正在导出自定义动态模板页面数据");
        List<CmsDynamicPageDO> list = dynamicPageService.selectListBySiteId(context.getSite().getId());
        context.saveData(CmsDynamicPageDO.TABLE_NAME, JsonUtils.toJsonString(list));
    }

    @Override
    public void onSiteImport(SiteImportContext context) {
        AsyncTaskManager.setTaskTenPercentProgressInfo("正在导入自定义动态模板页面数据");
        // cms_dynamic_page
        List<File> files = context.readDataFiles(CmsDynamicPageDO.TABLE_NAME);
        files.forEach(f -> {
            List<CmsDynamicPageDO> list = JsonUtils.parseArray(f, CmsDynamicPageDO.class);
            for (CmsDynamicPageDO data : list) {
                try {
                    data.setId(IdUtils.getSnowflakeId());
                    data.setSiteId(context.getSite().getId());
                    data.setCreator(context.getOperator());
                    Long count = dynamicPageService.selectCountByPath(data.getPath());
                    if (count > 0) {
                        data.setPath(data.getPath() + "_" + data.getId());
                    }
                    dynamicPageService.createDynamicPage(data);
                } catch (Exception e) {
                    AsyncTaskManager.addErrMessage("导入自定义动态模板页面失败：" + data.getName() + "[" + data.getCode() + "]");
                    log.error("Import dynamic page failed: {}", data.getCode(), e);
                }
            }
        });
    }
}
