package cn.iocoder.yudao.module.cms.service.pageWidget.impl;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsPageWidgetDO;
import cn.iocoder.yudao.module.cms.service.pageWidget.AbstractPageWidget;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * @author Lilia
 * @Description 手动控制区块
 * @date 2025/3/14 01:22
 **/
public class ManualPageWidget extends AbstractPageWidget {

    @Override
    public void add() {
        this.dealContentIgnoreFields();
        super.add();
    }

    @Override
    public void save() {
        this.dealContentIgnoreFields();
        super.save();
    }

    private void dealContentIgnoreFields() {
        CmsPageWidgetDO pageWidgetEntity = this.getPageWidgetEntity();
        List<ManualPageWidgetType.ItemData> rows = JsonUtils.parseArray(pageWidgetEntity.getContent(), ManualPageWidgetType.ItemData.class);
        if (Objects.nonNull(rows)) {
            rows.forEach(item -> item.setLogoSrc(null));
        } else {
            rows = Collections.emptyList();
        }
        pageWidgetEntity.setContent(JsonUtils.toJsonString(rows));
    }
}
