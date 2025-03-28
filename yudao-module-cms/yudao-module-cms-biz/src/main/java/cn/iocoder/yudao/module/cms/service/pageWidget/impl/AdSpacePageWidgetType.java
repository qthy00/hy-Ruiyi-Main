package cn.iocoder.yudao.module.cms.service.pageWidget.impl;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo.AdSpaceVO;
import cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo.CmsPageWidgetRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsPageWidgetDO;
import cn.iocoder.yudao.module.cms.dal.dto.AdSpaceProps;
import cn.iocoder.yudao.module.cms.service.pageWidget.AdSpacePageWidget;
import cn.iocoder.yudao.module.cms.service.pageWidget.IPageWidget;
import cn.iocoder.yudao.module.cms.service.pageWidget.IPageWidgetType;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description 广告位页面部件
 * @date 2025/2/26 15:49
 **/
@Component(IPageWidgetType.BEAN_NAME_PREFIX + AdSpacePageWidgetType.ID)
public class AdSpacePageWidgetType implements IPageWidgetType {

    public final static String ID = "ads";
    public final static String NAME = "广告位";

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
        return "/cms/adspace/editor";
    }

    @Override
    public IPageWidget loadPageWidget(CmsPageWidgetDO cmsPageWidget) {
        AdSpacePageWidget pw = new AdSpacePageWidget();
        pw.setPageWidgetEntity(cmsPageWidget);
        return pw;
    }

    @Override
    public IPageWidget newInstance() {
        return new AdSpacePageWidget();
    }

    @Override
    public CmsPageWidgetRespVO getPageWidgetVO(CmsPageWidgetDO pageWidget) {
        AdSpaceVO vo = BeanUtils.toBean(pageWidget, AdSpaceVO.class);
        vo.setContent(parseContent(pageWidget, null, true));
        return vo;
    }

    @Override
    public AdSpaceProps parseContent(CmsPageWidgetDO pageWidget, String publishPipeCode, boolean isPreview) {
        return JsonUtils.parseObject(pageWidget.getContent(), AdSpaceProps.class);
    }
}
