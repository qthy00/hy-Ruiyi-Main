package cn.iocoder.yudao.module.cms.service.internal.impl;

import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsPageWidgetDO;
import cn.iocoder.yudao.module.cms.service.advertisement.CmsPageWidgetService;
import cn.iocoder.yudao.module.cms.service.internal.IInternalDataType;
import cn.iocoder.yudao.module.cms.service.publish.CmsPublishService;
import freemarker.template.TemplateException;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.DATA_NOT_FOUND_BY_ID;

/**
 * @author Lilia
 * @Description 内部数据类型：页面组件
 * @date 2025/2/28 00:02
 **/
@RequiredArgsConstructor
@Component(IInternalDataType.BEAN_NAME_PREFIX + InternalDataType_PageWidget.ID)
public class InternalDataType_PageWidget implements IInternalDataType {

    public final static String ID = "page-widget";

    @Resource
    private final CmsPageWidgetService pageWidgetService;
    @Resource
    private final CmsPublishService publishService;

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getPageData(RequestData data) throws IOException, TemplateException {
        CmsPageWidgetDO pageWidget = pageWidgetService.getPageWidget(data.getDataId());
        if(Objects.isNull(pageWidget)){
            throw exception(DATA_NOT_FOUND_BY_ID, "pageWidgetId", data.getDataId());
        }
        return this.publishService.getPageWidgetPageData(pageWidget, data.isPreview());
    }
}
