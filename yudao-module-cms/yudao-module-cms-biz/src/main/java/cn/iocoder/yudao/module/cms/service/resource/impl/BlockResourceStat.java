package cn.iocoder.yudao.module.cms.service.resource.impl;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsPageWidgetDO;
import cn.iocoder.yudao.module.cms.dal.mysql.advertisement.CmsPageWidgetMapper;
import cn.iocoder.yudao.module.cms.service.internal.InternalURL;
import cn.iocoder.yudao.module.cms.service.pageWidget.impl.ManualPageWidgetType;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceStat;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * @author Lilia
 * @Description 自定义区块资源引用统计
 * @date 2025/4/12 05:48
 **/
@RequiredArgsConstructor
@Component(CmsResourceStat.BEAN_PREFIX + BlockResourceStat.TYPE)
public class BlockResourceStat implements CmsResourceStat {

    public static final String TYPE = "Block";

    private final CmsPageWidgetMapper pageWidgetMapper;

    private final ManualPageWidgetType manualPageWidgetType;

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public void statQuotedResource(Long siteId, Map<Long, Long> quotedResources) throws InterruptedException {
        int pageSize = 1000;
        long lastId = 0L;
        int count = 0;
        long total = pageWidgetMapper.selectCount(new LambdaQueryWrapperX<CmsPageWidgetDO>()
                .eq(CmsPageWidgetDO::getSiteId, siteId)
                .eq(CmsPageWidgetDO::getType, manualPageWidgetType.getId()));

        while (true) {
            LambdaQueryWrapper<CmsPageWidgetDO> q = new LambdaQueryWrapper<CmsPageWidgetDO>()
                    .select(List.of(CmsPageWidgetDO::getContent))
                    .eq(CmsPageWidgetDO::getSiteId, siteId)
                    .eq(CmsPageWidgetDO::getType, manualPageWidgetType.getId())
                    .gt(CmsPageWidgetDO::getId, lastId)
                    .orderByAsc(CmsPageWidgetDO::getId);
            Page<CmsPageWidgetDO> page = pageWidgetMapper.selectPage(new Page<>(0, pageSize, false), q);
            for (CmsPageWidgetDO pageWidget : page.getRecords()) {
                AsyncTaskManager.setTaskProgressInfo((int) (count * 100 / total),
                        "正在统计自定义区块资源引用：" + count + " / " + total + "]");
                lastId = pageWidget.getId();
                if (StringUtils.isNotEmpty(pageWidget.getContent())) {
                    List<ManualPageWidgetType.RowData> rowData = JsonUtils.parseArray(pageWidget.getContent(), ManualPageWidgetType.RowData.class);
                    if (Objects.nonNull(rowData)) {
                        rowData.forEach(row -> {
                            row.getItems().forEach(item -> {
                                InternalURL internalURL = InternalUrlUtils.parseInternalUrl(item.getLogo());
                                if (Objects.nonNull(internalURL)) {
                                    quotedResources.compute(internalURL.getId(), (k, v) -> Objects.isNull(v) ? 1 : v + 1);
                                }
                            });
                        });
                    }
                }
                AsyncTaskManager.checkInterrupt();
                count++;
            }
            if (page.getRecords().size() < pageSize) {
                break;
            }
        }
    }
}
