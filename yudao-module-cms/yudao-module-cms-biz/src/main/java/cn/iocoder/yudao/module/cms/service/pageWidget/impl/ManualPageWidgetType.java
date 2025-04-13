package cn.iocoder.yudao.module.cms.service.pageWidget.impl;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo.CmsPageWidgetRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo.ManualPageWidgetVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsPageWidgetDO;
import cn.iocoder.yudao.module.cms.service.pageWidget.IPageWidget;
import cn.iocoder.yudao.module.cms.service.pageWidget.IPageWidgetType;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Lilia
 * @Description 手动控制区块页面部件，此区块内容支持多行多列自定义控制
 * @date 2025/3/14 01:20
 **/
@RequiredArgsConstructor
@Component(IPageWidgetType.BEAN_NAME_PREFIX + ManualPageWidgetType.ID)
public class ManualPageWidgetType implements IPageWidgetType {

    public final static String ID = "manual";
    public final static String NAME = "自定义区块";

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public String getIcon() {
        return "el-icon-list";
    }

    @Override
    public String getRoute() {
        return "/cms/block/manual/editor";
    }

    @Override
    public IPageWidget loadPageWidget(CmsPageWidgetDO cmsPageWdiget) {
        ManualPageWidget pw = new ManualPageWidget();
        pw.setPageWidgetEntity(cmsPageWdiget);
        return pw;
    }

    @Override
    public IPageWidget newInstance() {
        return new ManualPageWidget();
    }

    @Override
    public CmsPageWidgetRespVO getPageWidgetVO(CmsPageWidgetDO pageWidget) {
        ManualPageWidgetVO vo = new ManualPageWidgetVO();
        BeanUtils.copyProperties(pageWidget, vo);
        vo.setContent(this.parseContent(pageWidget, null, true));
        return vo;
    }

    @Override
    public List<RowData> parseContent(CmsPageWidgetDO pageWidget, String publishPipeCode, boolean isPreview) {
        List<RowData> list = null;
        if (StrUtils.isNotEmpty(pageWidget.getContent())) {
            list = JsonUtils.parseArray(pageWidget.getContent(), RowData.class);
        }
        if (list == null) {
            list = List.of();
        }
        list.forEach(rd -> rd.getItems().forEach(item -> {
            item.setLogoSrc(InternalUrlUtils.getActualUrl(item.logo, publishPipeCode, isPreview));
            item.setLink(item.getUrl());
        }));
        return list;
    }


    @Getter
    @Setter
    public static class RowData {

        private List<ItemData> items;
    }

    @Getter
    @Setter
    public static class ItemData {

        private String title;

        private String titleStyle;

        private String summary;

        @Deprecated
        private String url;

        private String link;

        private String logo;

        private String logoSrc;

        private LocalDateTime publishDate;
    }
}
