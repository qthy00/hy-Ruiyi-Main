package cn.iocoder.yudao.module.cms.service.core.impl;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsPageWidgetDO;
import cn.iocoder.yudao.module.cms.service.advertisement.CmsPageWidgetService;
import cn.iocoder.yudao.module.cms.service.core.ICoreDataHandler;
import cn.iocoder.yudao.module.cms.service.pageWidget.impl.ManualPageWidgetType;
import cn.iocoder.yudao.module.cms.service.site.impl.SiteImportContext;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * @author Lilia
 * @Description 自定义区块页面部件内容核心数据处理器
 * @date 2025/3/14 01:17
 **/
@Component
@RequiredArgsConstructor
public class BlockCoreDataHandler implements ICoreDataHandler {

    private final CmsPageWidgetService pageWidgetService;

    @Override
    public void onSiteImport(SiteImportContext context) {
        AsyncTaskManager.setTaskTenPercentProgressInfo("正在处理自定义区块详情数据");
        LambdaQueryWrapperX<CmsPageWidgetDO> query = new LambdaQueryWrapperX<CmsPageWidgetDO>()
                .eq(CmsPageWidgetDO::getSiteId, context.getSite().getId())
                .eq(CmsPageWidgetDO::getType, ManualPageWidgetType.ID);
        List<CmsPageWidgetDO> pageWidgets = this.pageWidgetService.selectListByQuery(query);

        pageWidgets.forEach(pageWidget -> {
            if (StrUtils.isNotEmpty(pageWidget.getContent())) {
                List<ManualPageWidgetType.RowData> rowData = JsonUtils
                        .parseArray(pageWidget.getContent(), ManualPageWidgetType.RowData.class);
                if (Objects.nonNull(rowData)) {
                    rowData.forEach(row -> {
                        row.getItems().forEach(item -> {
                            // 处理iurl
                            item.setLogo(context.dealInternalUrl(item.getLogo()));
                            item.setUrl(context.dealInternalUrl(item.getUrl()));
                        });
                    });
                }
                pageWidget.setContent(JsonUtils.toJsonString(rowData));
            }
        });
        pageWidgetService.updatePageWidgetBatch(pageWidgets);
    }
}
